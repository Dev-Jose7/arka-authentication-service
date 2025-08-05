package com.jnet.identity_access.service;

import com.jnet.identity_access.dto.request.UserPasswordResetRequestDTO;
import com.jnet.identity_access.dto.request.UserRequestDTO;
import com.jnet.identity_access.dto.request.UserUpdateRequestDTO;
import com.jnet.identity_access.dto.response.UserResponseDTO;
import com.jnet.identity_access.model.User;

import java.util.List;
import java.util.UUID;

public interface IUserService {
    // To client
    UserResponseDTO createUser(UserRequestDTO request);
    List<UserResponseDTO> getUsers();
    UserResponseDTO getUserById(UUID id);
    List<UserResponseDTO> getUsersByFirstName(String firstName);
    List<UserResponseDTO> getUsersByLastName(String lastName);
    List<UserResponseDTO> getUsersByEmail(String email);
    UserResponseDTO updateUser(UUID id, UserUpdateRequestDTO request);
    UserResponseDTO passwordReset(UUID id, UserPasswordResetRequestDTO request);
    void deleteUser(UUID id);

    // To server
    User getUserByEmail(String email);
    User updateEmailState(User user, Boolean emailVerified);
    User updateFlagsUser(User user, Boolean enabled, Boolean accountNonExpired, Boolean accountNonLocked, Boolean credentialsNonExpired);
}
