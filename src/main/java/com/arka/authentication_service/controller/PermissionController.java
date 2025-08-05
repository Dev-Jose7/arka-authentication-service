package com.arka.authentication_service.controller;

import com.arka.authentication_service.dto.request.PermissionRequestDTO;
import com.arka.authentication_service.dto.request.PermissionUpdateRequestDTO;
import com.arka.authentication_service.dto.response.PermissionResponseDTO;
import com.arka.authentication_service.enums.PermissionType;
import com.arka.authentication_service.service.IPermissionService;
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
@RequestMapping("/permissions")
@RequiredArgsConstructor
@Tag(name = "Permission Controller", description = "Endpoints for managing system permissions")
@SecurityRequirement(name = "bearerAuth")
public class PermissionController {

    private final IPermissionService permissionService;

    @Operation(summary = "Create a new permission", description = "Creates a new permission and returns the created resource.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Permission created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @PreAuthorize("hasAuthority('PERMISSION_CREATE')")
    @PostMapping
    public ResponseEntity<PermissionResponseDTO> createPermission(
            @Valid @RequestBody PermissionRequestDTO request) {
        PermissionResponseDTO response = permissionService.createPermission(request);
        URI location = WebUtil.buildLocation("/permissions", response.getId());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Get all permissions", description = "Returns a list of all available permissions.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of permissions returned"),
            @ApiResponse(responseCode = "204", description = "No permissions found")
    })
    @PreAuthorize("hasAuthority('PERMISSION_READ')")
    @GetMapping
    public ResponseEntity<List<PermissionResponseDTO>> getPermissions() {
        return ResponseUtil.respondList(permissionService.getPermissions());
    }

    @Operation(summary = "Get permission by ID", description = "Returns a permission by its UUID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Permission found and returned"),
            @ApiResponse(responseCode = "404", description = "Permission not found with provided ID")
    })
    @PreAuthorize("hasAuthority('PERMISSION_READ')")
    @GetMapping("/{id}")
    public ResponseEntity<PermissionResponseDTO> getPermissionById(
            @Parameter(description = "UUID of the permission to retrieve", required = true)
            @PathVariable UUID id) {
        return ResponseEntity.ok(permissionService.getPermissionById(id));
    }

    @Operation(summary = "Get permissions by name", description = "Returns a list of permissions that contain the given name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of permissions returned"),
            @ApiResponse(responseCode = "204", description = "No permissions found with given name")
    })
    @PreAuthorize("hasAuthority('PERMISSION_READ')")
    @GetMapping("/name/{name}")
    public ResponseEntity<PermissionResponseDTO> getPermissionsByName(
            @Parameter(description = "Name of the permission to search", required = true)
            @PathVariable PermissionType name) {
        return ResponseEntity.ok(permissionService.getPermissionsByName(name));
    }

    @Operation(summary = "Update permission", description = "Updates a permission with the given ID and request data.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Permission updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Permission not found")
    })
    @PreAuthorize("hasAuthority('PERMISSION_UPDATE')")
    @PutMapping("/{id}")
    public ResponseEntity<PermissionResponseDTO> updatePermission(
            @Parameter(description = "UUID of the permission to update", required = true)
            @PathVariable UUID id,
            @Valid @RequestBody PermissionUpdateRequestDTO request) {
        return ResponseEntity.ok(permissionService.updatePermission(id, request));
    }

    @Operation(summary = "Delete permission", description = "Deletes a permission based on the provided ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Permission deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Permission not found")
    })
    @PreAuthorize("hasAuthority('PERMISSION_DELETE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePermission(
            @Parameter(description = "UUID of the permission to delete", required = true)
            @PathVariable UUID id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }
}