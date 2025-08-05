package com.arka.authentication_service.controller;

import com.arka.authentication_service.dto.request.UserPasswordResetRequestDTO;
import com.arka.authentication_service.dto.request.UserRequestDTO;
import com.arka.authentication_service.dto.request.UserUpdateRequestDTO;
import com.arka.authentication_service.dto.response.UserResponseDTO;
import com.arka.authentication_service.service.IUserService;
import com.arka.authentication_service.util.WebUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final IUserService userService;

    @Operation(summary = "Create a new user", description = "Creates a user with the given information and returns the created resource.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @PreAuthorize("hasAuthority('USER_CREATE')")
    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.createUser(request);
        URI location = WebUtil.buildLocation("/users", response.getId());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Get all users", description = "Returns a list of all registered users.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of users returned"),
            @ApiResponse(responseCode = "204", description = "No users found")
    })
    @PreAuthorize("hasAuthority('USER_READ')")
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getUsers() {
        List<UserResponseDTO> response = userService.getUsers();
        return response.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(response);
    }

    @Operation(summary = "Get user by ID", description = "Returns a user based on the given ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_READ')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUsersById(
            @Parameter(description = "UUID of the user to retrieve", required = true)
            @PathVariable UUID id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @Operation(summary = "Get users by first name", description = "Returns a list of users with a matching first name.")
    @PreAuthorize("hasAuthority('USER_READ')")
    @GetMapping("/firstname/{firstName}")
    public ResponseEntity<List<UserResponseDTO>> getUsersByFirstName(
            @Parameter(description = "First name to search for", required = true)
            @PathVariable String firstName) {
        List<UserResponseDTO> response = userService.getUsersByFirstName(firstName);
        return response.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(response);
    }

    @Operation(summary = "Get users by last name", description = "Returns a list of users with a matching last name.")
    @PreAuthorize("hasAuthority('USER_READ')")
    @GetMapping("/lastname/{lastName}")
    public ResponseEntity<List<UserResponseDTO>> getUsersByLastName(
            @Parameter(description = "Last name to search for", required = true)
            @PathVariable String lastName) {
        List<UserResponseDTO> response = userService.getUsersByLastName(lastName);
        return response.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(response);
    }

    @Operation(summary = "Get users by email", description = "Returns a list of users that contain the given email value.")
    @PreAuthorize("hasAuthority('USER_READ')")
    @GetMapping("/email")
    public ResponseEntity<List<UserResponseDTO>> getUsersByEmail(
            @Parameter(description = "Email to search for", required = true)
            @RequestParam String email) {
        List<UserResponseDTO> response = userService.getUsersByEmail(email);
        return response.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(response);
    }

    @Operation(summary = "Update user", description = "Updates a user with the provided data.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @Parameter(description = "UUID of the user to update", required = true)
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequestDTO request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @Operation(summary = "Reset user password", description = "Resets the password for a user with the given ID. This operation is typically performed after verifying the user's identity (e.g., via email/token).")
    @SecurityRequirement(name = "")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password reset successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "404", description = "User not found or invalid reset token")
    })
    @PostMapping("/{id}/password-reset")
    public ResponseEntity<UserResponseDTO> passwordReset(
            @Parameter(description = "UUID of the user whose password is being reset", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Contains reset token and new password", required = true)
            @Valid @RequestBody UserPasswordResetRequestDTO request) {
        return ResponseEntity.ok(userService.passwordReset(id, request));
    }

    @Operation(summary = "Delete user", description = "Deletes a user by the given ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "User deleted successfully"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_DELETE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "UUID of the user to delete", required = true)
            @PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
