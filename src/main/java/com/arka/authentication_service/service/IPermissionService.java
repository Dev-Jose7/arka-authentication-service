package com.arka.authentication_service.service;

import com.arka.authentication_service.dto.request.PermissionRequestDTO;
import com.arka.authentication_service.dto.request.PermissionUpdateRequestDTO;
import com.arka.authentication_service.dto.response.PermissionResponseDTO;
import com.arka.authentication_service.enums.PermissionType;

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