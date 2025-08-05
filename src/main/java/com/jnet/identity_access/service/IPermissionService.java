package com.jnet.identity_access.service;

import com.jnet.identity_access.dto.request.PermissionRequestDTO;
import com.jnet.identity_access.dto.request.PermissionUpdateRequestDTO;
import com.jnet.identity_access.dto.response.PermissionResponseDTO;
import com.jnet.identity_access.enums.PermissionType;

import java.util.List;
import java.util.UUID;

public interface IPermissionService {
    PermissionResponseDTO createPermission(PermissionRequestDTO request);
    List<PermissionResponseDTO> getPermissions();
    PermissionResponseDTO getPermissionById(UUID id);
    PermissionResponseDTO getPermissionsByName(PermissionType name);
    PermissionResponseDTO updatePermission(UUID id, PermissionUpdateRequestDTO request);
    void deletePermission(UUID id);
}