package com.jnet.identity_access.service;

import com.jnet.identity_access.dto.request.UserRequestDTO;
import com.jnet.identity_access.dto.request.UserUpdateRequestDTO;
import com.jnet.identity_access.dto.response.UserResponseDTO;

import java.util.List;
import java.util.UUID;

public interface IUserService {
    UserResponseDTO createUser(UserRequestDTO request);
    List<UserResponseDTO> getUsers();
    UserResponseDTO getUserById(UUID id);
    List<UserResponseDTO> getUsersByFirstName(String firstName);
    List<UserResponseDTO> getUsersByLastName(String lastName);
    List<UserResponseDTO> getUsersByEmail(String email);
    UserResponseDTO updateUser(UUID id, UserUpdateRequestDTO request);
    void deleteUser(UUID id);
}
