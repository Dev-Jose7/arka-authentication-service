package com.arka.authentication_service.controller;

import com.arka.authentication_service.dto.request.RoleRequestDTO;
import com.arka.authentication_service.dto.request.RoleUpdateRequestDTO;
import com.arka.authentication_service.dto.response.RoleResponseDTO;
import com.arka.authentication_service.enums.RoleType;
import com.arka.authentication_service.service.IRoleService;
import com.arka.authentication_service.util.ResponseUtil;
import com.arka.authentication_service.util.WebUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@Tag(name = "Role Controller", description = "Endpoints for managing roles in the system")
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final IRoleService roleService;

    @Operation(summary = "Create a new role", description = "Creates a role with the given information and returns the created resource.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Role created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @PreAuthorize("hasAuthority('ROLE_CREATE')")
    @PostMapping
    public ResponseEntity<RoleResponseDTO> createRole(@Valid @RequestBody RoleRequestDTO request){
        RoleResponseDTO response = roleService.createRole(request);
        URI location = WebUtil.buildLocation("/roles", response.getId());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Get all roles", description = "Returns a list of all available roles.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of roles returned"),
            @ApiResponse(responseCode = "204", description = "No roles found")
    })
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @GetMapping
    public ResponseEntity<List<RoleResponseDTO>> getRoles(){
        return ResponseUtil.respondList(roleService.getRoles());
    }

    @Operation(summary = "Get role by ID", description = "Returns a role based on the given ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Role found and returned"),
            @ApiResponse(responseCode = "404", description = "Role not found with provided ID")
    })
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> getRoleById(
            @Parameter(description = "UUID of the role to retrieve", required = true)
            @PathVariable UUID id){
        return ResponseEntity.ok(roleService.getRoleById(id));
    }

    @Operation(summary = "Get roles by name", description = "Returns a list of roles that match the given name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of roles returned"),
            @ApiResponse(responseCode = "204", description = "No roles found with given name")
    })
    @PreAuthorize("hasAuthority('ROLE_READ')")
    @GetMapping("/name/{name}")
    public ResponseEntity<RoleResponseDTO> getRolesByName(
            @Parameter(description = "Name of the role to search", required = true)
            @PathVariable RoleType name){
        return ResponseEntity.ok(roleService.getRolesByName(name));
    }

    @Operation(summary = "Update role", description = "Updates a role with the given ID and request data.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Role updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "404", description = "Role not found")
    })
    @PreAuthorize("hasAuthority('ROLE_UPDATE')")
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDTO> updateRole(
            @Parameter(description = "UUID of the role to update", required = true)
            @PathVariable UUID id,
            @Valid @RequestBody RoleUpdateRequestDTO request){
        return ResponseEntity.ok(roleService.updateRole(id, request));
    }

    @Operation(summary = "Delete role", description = "Deletes a role based on the provided ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Role deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Role not found")
    })
    @PreAuthorize("hasAuthority('ROLE_DELETE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(
            @Parameter(description = "UUID of the role to delete", required = true)
            @PathVariable UUID id){
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }
}