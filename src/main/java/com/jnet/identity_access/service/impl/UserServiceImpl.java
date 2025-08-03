package com.jnet.identity_access.service.impl;

import com.jnet.identity_access.dto.request.UserRequestDTO;
import com.jnet.identity_access.dto.request.UserUpdateRequestDTO;
import com.jnet.identity_access.dto.response.UserResponseDTO;
import com.jnet.identity_access.enums.RoleType;
import com.jnet.identity_access.enums.TokenType;
import com.jnet.identity_access.exception.PasswordSameAsCurrentException;
import com.jnet.identity_access.exception.ResourceAlreadyExistsException;
import com.jnet.identity_access.exception.ResourceNotFoundException;
import com.jnet.identity_access.model.Role;
import com.jnet.identity_access.model.User;
import com.jnet.identity_access.repository.RoleRepository;
import com.jnet.identity_access.repository.UserRepository;
import com.jnet.identity_access.service.IUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements IUserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserResponseDTO createUser(UserRequestDTO request) {
        User user = userRepository.save(createEntity(request));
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
        User updatedUser = updateEntity(request, id);
        return createResponse(userRepository.save(updatedUser));
    }

    @Override
    public void deleteUser(UUID id) {
        userRepository.delete(getUserByIdOrException(id));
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

    private void validateUniqueEmail(String email, UUID id){
        boolean exists = id == null
                ? userRepository.existsByEmailIgnoreCase(email)
                : userRepository.existsByEmailIgnoreCaseAndIdNot(email, id);

        if(exists) throw new ResourceAlreadyExistsException("Existing email.");
    }

    public String validatePassword(String rawPassword, String encodePassword){
        if(passwordEncoder.matches(rawPassword, encodePassword)){
            throw new PasswordSameAsCurrentException();
        }

        return passwordEncoder.encode(rawPassword);
    }

    private User createEntity(UserRequestDTO request){
        validateUniqueEmail(request.getEmail(), null);

        User newUser = new User();
        newUser.setFirstName(request.getFirstName());
        newUser.setLastName(request.getLastName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setRoles(getRolesForUser(null));
        newUser.setEnabled(false);
        newUser.setAccountNonExpired(true);
        newUser.setAccountNonLocked(true);
        newUser.setCredentialsNonExpired(true);
        return newUser;
    }

    private User updateEntity(UserUpdateRequestDTO request, UUID id){
        User oldUser = getUserByIdOrException(id);
        if(request.getEmail() != null) validateUniqueEmail(request.getEmail(), id);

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

    private List<UserResponseDTO> createResponseList(List<User> users){
        List<UserResponseDTO> responseList = new ArrayList<>();
        users.forEach(user -> responseList.add(createResponse(user)));
        return responseList;
    }
}
