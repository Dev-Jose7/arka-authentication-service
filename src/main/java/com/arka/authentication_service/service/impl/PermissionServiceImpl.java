package com.arka.authentication_service.service.impl;

import com.arka.authentication_service.dto.request.PermissionRequestDTO;
import com.arka.authentication_service.dto.request.PermissionUpdateRequestDTO;
import com.arka.authentication_service.dto.response.PermissionResponseDTO;
import com.arka.authentication_service.enums.PermissionType;
import com.arka.authentication_service.exception.ResourceAlreadyExistsException;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.model.Permission;
import com.arka.authentication_service.repository.PermissionRepository;
import com.arka.authentication_service.service.IPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements IPermissionService {

    private final PermissionRepository permissionRepository;

    @Override
    public PermissionResponseDTO createPermission(PermissionRequestDTO request) {
        Permission permission = permissionRepository.save(createEntity(request));
        return createResponse(permission);
    }

    @Override
    public List<PermissionResponseDTO> getPermissions() {
        return createResponseList(permissionRepository.findAll());
    }

    @Override
    public PermissionResponseDTO getPermissionById(UUID id) {
        return createResponse(getPermissionByIdOrException(id));
    }

    @Override
    public PermissionResponseDTO getPermissionsByName(PermissionType name) {
        return createResponse(getPermissionByNameOrException(name));
    }

    @Override
    public PermissionResponseDTO updatePermission(UUID id, PermissionUpdateRequestDTO request) {
        Permission permission = permissionRepository.save(updateEntity(request, id));
        return createResponse(permission);
    }

    @Override
    public void deletePermission(UUID id) {
        Permission permission = getPermissionByIdOrException(id);
        permissionRepository.delete(permission);
    }

    // Auxiliary methods

    private Permission getPermissionByIdOrException(UUID id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found."));
    }

    private Permission getPermissionByNameOrException(PermissionType name){
        return permissionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found by name: " + name));
    }

    private void validateUniqueName(PermissionType name, UUID id) {
        boolean exists = id == null
                ? permissionRepository.existsByName(name)
                : permissionRepository.existsByNameAndIdNot(name, id);

        if (exists) throw new ResourceAlreadyExistsException("Existing permission.");
    }

    private Permission createEntity(PermissionRequestDTO request) {
        validateUniqueName(request.getName(), null);

        Permission newPermission = new Permission();
        newPermission.setName(request.getName());
        return newPermission;
    }

    private Permission updateEntity(PermissionUpdateRequestDTO request, UUID id) {
        Permission oldPermission = getPermissionByIdOrException(id);
        if (request.getName() != null) validateUniqueName(request.getName(), id);

        Permission updatedPermission = new Permission();
        updatedPermission.setId(oldPermission.getId());
        updatedPermission.setName(request.getName() == null ? oldPermission.getName() : request.getName());
        return updatedPermission;
    }

    private PermissionResponseDTO createResponse(Permission permission) {
        return new PermissionResponseDTO(
                permission.getId(),
                permission.getName(),
                permission.getCreatedAt(),
                permission.getUpdatedAt()
        );
    }

    private List<PermissionResponseDTO> createResponseList(List<Permission> permissions) {
        List<PermissionResponseDTO> responseList = new ArrayList<>();
        permissions.forEach(permission -> responseList.add(createResponse(permission)));
        return responseList;
    }
}