package com.arka.authentication_service.service.impl;

import com.arka.authentication_service.dto.request.RoleRequestDTO;
import com.arka.authentication_service.dto.request.RoleUpdateRequestDTO;
import com.arka.authentication_service.dto.response.PermissionResponseDTO;
import com.arka.authentication_service.dto.response.RoleResponseDTO;
import com.arka.authentication_service.enums.PermissionType;
import com.arka.authentication_service.enums.RoleType;
import com.arka.authentication_service.exception.ResourceAlreadyExistsException;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.model.Permission;
import com.arka.authentication_service.model.Role;
import com.arka.authentication_service.repository.PermissionRepository;
import com.arka.authentication_service.repository.RoleRepository;
import com.arka.authentication_service.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private static final Set<PermissionType> DEFAULT_PERMISSIONS = Set.of(PermissionType.PERMISSION_CREATE, PermissionType.PERMISSION_READ);

    @Override
    public RoleResponseDTO createRole(RoleRequestDTO request) {
        Role role = roleRepository.save(createEntity(request));
        return createResponse(role);
    }

    @Override
    public List<RoleResponseDTO> getRoles() {
        return createResponseList(roleRepository.findAll());
    }

    @Override
    public RoleResponseDTO getRoleById(UUID id) {
        return createResponse(getRoleByIdOrException(id));
    }

    @Override
    public RoleResponseDTO getRolesByName(RoleType name) {
        return createResponse(getRoleByNameOrException(name));
    }

    @Override
    public RoleResponseDTO updateRole(UUID id, RoleUpdateRequestDTO request) {
        Role role = roleRepository.save(updateEntity(request, id));
        return createResponse(role);
    }

    @Override
    public void deleteRole(UUID id) {
        Role role = getRoleByIdOrException(id);
        roleRepository.delete(role);
    }

    // Auxiliary methods

    private Role getRoleByIdOrException(UUID id){
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found."));
    }

    private Role getRoleByNameOrException(RoleType name){
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found."));
    }

    private Permission getPermissionByNameOrException(PermissionType name){
        return permissionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found."));
    }

    private Set<Permission> getPermissionsByName(Set<PermissionType> permissions){
        return (permissions == null || permissions.isEmpty() ? DEFAULT_PERMISSIONS : permissions)
                .stream()
                .map(this::getPermissionByNameOrException)
                .collect(Collectors.toSet());
    }

    private void validateUniqueName(RoleType name, UUID id){
        boolean exists = id == null
                ? roleRepository.existsByName(name)
                : roleRepository.existsByNameAndIdNot(name, id);

        if (exists) throw new ResourceAlreadyExistsException("Existing role.");
    }

    private Role createEntity(RoleRequestDTO request){
        validateUniqueName(request.getName(), null);

        Role newRole = new Role();
        newRole.setName(request.getName());
        newRole.setPermissions(request.getPermissions() == null
                ? getPermissionsByName(null)
                : getPermissionsByName(request.getPermissions()));
        return newRole;
    }

    private Role updateEntity(RoleUpdateRequestDTO request, UUID id){
        Role oldRole = getRoleByIdOrException(id);
        if (request.getName() != null) validateUniqueName(request.getName(), id);

        Role updatedRole = new Role();
        updatedRole.setId(oldRole.getId());
        updatedRole.setName(request.getName() == null
                ? oldRole.getName()
                : request.getName());
        updatedRole.setPermissions(request.getPermissions() == null
                ? oldRole.getPermissions()
                : getPermissionsByName(request.getPermissions()));
        return updatedRole;
    }

    private RoleResponseDTO createResponse(Role role){
        return new RoleResponseDTO(
                role.getId(),
                role.getName(),
                createResponseList(role.getPermissions()),
                role.getCreatedAt(),
                role.getUpdatedAt()
        );
    }

    private PermissionResponseDTO createResponse(Permission permission){
        return new PermissionResponseDTO(
                permission.getId(),
                permission.getName(),
                permission.getCreatedAt(),
                permission.getUpdatedAt()
        );
    }

    private List<PermissionResponseDTO> createResponseList(Set<Permission> permissions){
        List<PermissionResponseDTO> responseList = new ArrayList<>();
        permissions.forEach(permission -> responseList.add(createResponse(permission)));
        return responseList;
    }

    private List<RoleResponseDTO> createResponseList(List<Role> roles){
        List<RoleResponseDTO> responseList = new ArrayList<>();
        roles.forEach(role -> responseList.add(createResponse(role)));
        return responseList;
    }
}
