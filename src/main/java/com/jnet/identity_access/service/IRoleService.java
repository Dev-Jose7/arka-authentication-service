package com.jnet.identity_access.service;

import com.jnet.identity_access.dto.request.RoleRequestDTO;
import com.jnet.identity_access.dto.request.RoleUpdateRequestDTO;
import com.jnet.identity_access.dto.response.RoleResponseDTO;
import com.jnet.identity_access.enums.RoleType;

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
