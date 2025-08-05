package com.arka.authentication_service.service.impl;

import com.arka.authentication_service.dto.request.UserPasswordResetRequestDTO;
import com.arka.authentication_service.dto.request.UserRequestDTO;
import com.arka.authentication_service.dto.request.UserUpdateRequestDTO;
import com.arka.authentication_service.dto.response.UserResponseDTO;
import com.arka.authentication_service.enums.RoleType;
import com.arka.authentication_service.exception.PasswordSameAsCurrentException;
import com.arka.authentication_service.exception.ResourceAlreadyExistsException;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.model.Role;
import com.arka.authentication_service.model.Token;
import com.arka.authentication_service.model.User;
import com.arka.authentication_service.repository.RoleRepository;
import com.arka.authentication_service.repository.TokenRepository;
import com.arka.authentication_service.repository.UserRepository;
import com.arka.authentication_service.security.auth.dto.request.EmailRecipientRequestDTO;
import com.arka.authentication_service.security.auth.service.IEmailVerificationService;
import com.arka.authentication_service.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final IEmailVerificationService emailVerificationService;

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        User user = userRepository.save(createEntity(request));
        emailVerificationService.sendEmailVerificationToken(toEmailRecipientDto(user.getEmail()));
        return createResponse(user);
    }

    @Override
    public List<UserResponseDTO> getUsers() {
        return createResponseList(userRepository.findAll());
    }

    @Override
    public UserResponseDTO getUserById(UUID id) {
        return createResponse(getUserByIdOrException(id));
    }

    @Override
    public List<UserResponseDTO> getUsersByFirstName(String firstName) {
        return createResponseList(userRepository.findAllByFirstNameContainingIgnoreCase(firstName));
    }

    @Override
    public List<UserResponseDTO> getUsersByLastName(String lastName) {
        return createResponseList(userRepository.findAllByLastNameContainingIgnoreCase(lastName));
    }

    @Override
    public List<UserResponseDTO> getUsersByEmail(String email) {
        return createResponseList(userRepository.findAllByEmailContainingIgnoreCase(email));
    }

    @Override
    public UserResponseDTO updateUser(UUID id, UserUpdateRequestDTO request) {
        User oldUser = getUserByIdOrException(id);
        boolean emailChanged = checkEmailChanged(request.getEmail(), oldUser.getEmail());
        User updatedUser = userRepository.save(updateEntity(request, id));
        if (emailChanged) {
            invalidateTokensByUser(id);
            emailVerificationService.sendEmailVerificationToken(toEmailRecipientDto(updatedUser.getEmail()));
        }
        return createResponse(updatedUser);
    }

    @Override
    public UserResponseDTO passwordReset(UUID id, UserPasswordResetRequestDTO request) {
        User user = getUserByIdOrException(id);
        String passwordEncoded = validatePassword(request.getNewPassword(), user.getPassword());

        user.setPassword(passwordEncoded);
        return createResponse(userRepository.save(user));
    }

    @Override
    public void deleteUser(UUID id) {
        userRepository.delete(getUserByIdOrException(id));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found by email: " + email));
    }

    @Override
    public User updateEmailState(User user, Boolean emailVerified) {
        user.setEmailVerified(emailVerified == null ? user.isEmailVerified() : emailVerified);
        return userRepository.save(user);
    }

    @Override
    public User updateFlagsUser(User user,
                                Boolean enabled,
                                Boolean accountNonExpired,
                                Boolean accountNonLocked,
                                Boolean credentialsNonExpired) {

        user.setEnabled(enabled == null ? user.isEnabled() : enabled);
        user.setAccountNonExpired(accountNonExpired == null ? user.isAccountNonExpired() : accountNonExpired);
        user.setAccountNonLocked(accountNonLocked == null ? user.isAccountNonLocked() : accountNonLocked);
        user.setCredentialsNonExpired(credentialsNonExpired == null ? user.isCredentialsNonExpired() : credentialsNonExpired);

        return userRepository.save(user);
    }

    // Auxiliary methods

    private User getUserByIdOrException(UUID id){
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private Role getRoleByNameOrException(RoleType name){
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found."));
    }

    private Set<Role> getRolesForUser(UUID id){
        return id == null
                ? new HashSet<>(Set.of(getRoleByNameOrException(RoleType.USER)))
                : getUserByIdOrException(id).getRoles();
    }

    private boolean checkEmailChanged(String requestEmail, String userEmail){
        return requestEmail != null && !requestEmail.equalsIgnoreCase(userEmail);
    }

    private void validateUniqueEmail(String email, UUID id){
        boolean exists = id == null
                ? userRepository.existsByEmailIgnoreCase(email)
                : userRepository.existsByEmailIgnoreCaseAndIdNot(email, id);

        if(exists) throw new ResourceAlreadyExistsException("Existing email.");
    }

    public String validatePassword(String rawPassword, String passwordEncoded){
        if(passwordEncoder.matches(rawPassword, passwordEncoded)){
            throw new PasswordSameAsCurrentException("The new password must be different from the current password.");
        }

        return passwordEncoder.encode(rawPassword);
    }

    public void invalidateTokensByUser(UUID id){
        List<Token> tokens = tokenRepository.findAllByUserIdAndExpiredFalseAndRevokedFalse(id);

        if (!tokens.isEmpty()){
            for (Token token : tokens) {
                token.setRevoked(true);
                token.setExpired(true);
            }
            tokenRepository.saveAll(tokens);
        }
    }

    private User createEntity(UserRequestDTO request){
        validateUniqueEmail(request.getEmail(), null);

        User newUser = new User();
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setRoles(getRolesForUser(null));
        newUser.setEmailVerified(false);
        newUser.setEnabled(true);
        newUser.setAccountNonExpired(true);
        newUser.setAccountNonLocked(true);
        newUser.setCredentialsNonExpired(true);

        return newUser;
    }

    private User updateEntity(UserUpdateRequestDTO request, UUID id){
        User oldUser = getUserByIdOrException(id);

        boolean emailChanged = checkEmailChanged(request.getEmail(), oldUser.getEmail());
        if (emailChanged) validateUniqueEmail(request.getEmail(), id);

        User updatedUser = new User();
        updatedUser.setId(oldUser.getId());
        updatedUser.setFirstName(request.getFirstName() == null ? oldUser.getFirstName() : request.getFirstName());
        updatedUser.setLastName(request.getLastName() == null ? oldUser.getLastName() : request.getLastName());
        updatedUser.setEmail(request.getEmail() == null ? oldUser.getEmail() : request.getEmail());
        updatedUser.setPassword(request.getPassword() == null ? oldUser.getPassword() : validatePassword(request.getPassword(), oldUser.getPassword()));
        updatedUser.setRoles(oldUser.getRoles());
        updatedUser.setEnabled(oldUser.isEnabled());
        updatedUser.setAccountNonExpired(oldUser.isAccountNonExpired());
        updatedUser.setAccountNonLocked(oldUser.isAccountNonLocked());
        updatedUser.setCredentialsNonExpired(oldUser.isCredentialsNonExpired());

        return updatedUser;
    }

    private UserResponseDTO createResponse(User user){
        return new UserResponseDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPreviousLogin()
        );
    }

    private EmailRecipientRequestDTO toEmailRecipientDto(String email) {
        EmailRecipientRequestDTO dto = new EmailRecipientRequestDTO();
        dto.setEmailRecipient(email);
        return dto;
    }

    private List<UserResponseDTO> createResponseList(List<User> users){
        List<UserResponseDTO> responseList = new ArrayList<>();
        users.forEach(user -> responseList.add(createResponse(user)));
        return responseList;
    }
}
