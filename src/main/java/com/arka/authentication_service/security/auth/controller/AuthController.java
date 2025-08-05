package com.arka.authentication_service.security.auth.controller;

import com.arka.authentication_service.dto.request.UserRequestDTO;
import com.arka.authentication_service.dto.response.UserResponseDTO;
import com.arka.authentication_service.security.auth.dto.request.AuthRequestDTO;
import com.arka.authentication_service.security.auth.dto.response.AuthResponseDTO;
import com.arka.authentication_service.security.auth.dto.request.RefreshRequestDTO;
import com.arka.authentication_service.security.auth.service.IAuthService;
import com.arka.authentication_service.service.IUserService;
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
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth Controller", description = "Endpoints for user authentication and registration")
public class AuthController {

    private final IAuthService authService;
    private final IUserService userService;

    @Operation(summary = "Login", description = "Authenticates a user and returns access and refresh tokens.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Authentication successful"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Authentication failed")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Parameter(description = "User credentials", required = true)
            @Valid @RequestBody AuthRequestDTO request) {
        return ResponseEntity.ok(authService.authentication(request));
    }

    @Operation(summary = "Register", description = "Registers a new user and returns their details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body")
    })
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(
            @Parameter(description = "User registration data", required = true)
            @Valid @RequestBody UserRequestDTO request) {
        UserResponseDTO response = userService.createUser(request);
        URI location = WebUtil.buildLocation("/users", response.getId());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Refresh", description = "Get new tokens when the access token is about to expire.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tokens generated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Authentication failed")
    })
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(
            @Parameter(description = "Refresh token value", required = true)
            @Valid @RequestBody RefreshRequestDTO request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @Operation(summary = "Logout", description = "Revokes both the access and refresh tokens to securely log out.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Tokens revoked successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request body"),
            @ApiResponse(responseCode = "401", description = "Authentication failed")
    })
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Parameter(description = "Refresh token value, access token in authorization of the header request")
            @Valid @RequestBody RefreshRequestDTO request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }
}