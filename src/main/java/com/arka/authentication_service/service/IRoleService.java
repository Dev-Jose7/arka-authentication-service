package com.arka.authentication_service.service;

import com.arka.authentication_service.dto.request.RoleRequestDTO;
import com.arka.authentication_service.dto.request.RoleUpdateRequestDTO;
import com.arka.authentication_service.dto.response.RoleResponseDTO;
import com.arka.authentication_service.enums.RoleType;

import java.util.List;
import java.util.UUID;

public interface IRoleService {
    RoleResponseDTO createRole(RoleRequestDTO request);
    List<RoleResponseDTO> getRoles();
    RoleResponseDTO getRoleById(UUID id);
    RoleResponseDTO getRolesByName(RoleType name);
    RoleResponseDTO updateRole(UUID id, RoleUpdateRequestDTO request);
    void deleteRole(UUID id);
}
