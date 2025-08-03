package com.jnet.identity_access.controller;

import com.jnet.identity_access.dto.request.TokenRequestDTO;
import com.jnet.identity_access.dto.request.TokenUpdateRequestDTO;
import com.jnet.identity_access.dto.response.TokenResponseDTO;
import com.jnet.identity_access.enums.TokenType;
import com.jnet.identity_access.service.ITokenService;
import com.jnet.identity_access.util.ResponseUtil;
import com.jnet.identity_access.util.WebUtil;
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
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tokens")
@RequiredArgsConstructor
@Tag(name = "Token Controller", description = "Endpoints for managing authentication tokens")
@SecurityRequirement(name = "bearerAuth")
public class TokenController {

    private final ITokenService tokenService;

    @Operation(summary = "Create a new token", description = "Generates and stores a new token")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Token created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @PostMapping
    public ResponseEntity<TokenResponseDTO> createToken(@Valid @RequestBody TokenRequestDTO request) {
        TokenResponseDTO response = tokenService.createToken(request);
        URI location = WebUtil.buildLocation("/tokens", response.getId());
        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Get all tokens", description = "Returns a list of all tokens")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tokens found"),
            @ApiResponse(responseCode = "204", description = "No tokens available")
    })
    @GetMapping
    public ResponseEntity<List<TokenResponseDTO>> getTokens() {
        return ResponseUtil.respondList(tokenService.getTokens());
    }

    @Operation(summary = "Get token by ID", description = "Returns a token by its UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token found"),
            @ApiResponse(responseCode = "404", description = "Token not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TokenResponseDTO> getTokenById(
            @Parameter(description = "UUID of the token") @PathVariable UUID id) {
        return ResponseEntity.ok(tokenService.getTokenById(id));
    }

    @Operation(summary = "Get tokens by value", description = "Returns tokens matching the token value")
    @GetMapping("/value")
    public ResponseEntity<List<TokenResponseDTO>> getTokensByValue(
            @Parameter(description = "Token value to search") @RequestParam String value) {
        return ResponseUtil.respondList(tokenService.getTokensByValue(value));
    }

    @Operation(summary = "Get tokens by type", description = "Returns tokens filtered by TokenType")
    @GetMapping("/type")
    public ResponseEntity<List<TokenResponseDTO>> getTokensByType(
            @Parameter(description = "TokenType value to filter") @RequestParam TokenType type) {
        return ResponseUtil.respondList(tokenService.getTokensByType(type));
    }

    @Operation(summary = "Get tokens by user ID", description = "Returns all tokens issued to a specific user")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TokenResponseDTO>> getTokensByUserId(
            @Parameter(description = "UUID of the user") @PathVariable UUID userId) {
        return ResponseUtil.respondList(tokenService.getTokensByUserId(userId));
    }

    @Operation(summary = "Get valid tokens by user ID", description = "Returns only valid tokens for a user")
    @GetMapping("/user/{userId}/valid")
    public ResponseEntity<List<TokenResponseDTO>> getValidTokensByUserId(
            @Parameter(description = "UUID of the user") @PathVariable UUID userId) {
        return ResponseUtil.respondList(tokenService.getValidTokensByUserId(userId));
    }

    @Operation(summary = "Get tokens by expiration", description = "Returns tokens by their expiration state")
    @GetMapping("/expired")
    public ResponseEntity<List<TokenResponseDTO>> getTokensByExpired(
            @Parameter(description = "True to find expired tokens, false otherwise") @RequestParam boolean expired) {
        return ResponseUtil.respondList(tokenService.getTokensByExpired(expired));
    }

    @Operation(summary = "Get tokens by revoked status", description = "Returns tokens filtered by revoked status")
    @GetMapping("/revoked")
    public ResponseEntity<List<TokenResponseDTO>> getTokensByRevoked(
            @Parameter(description = "True to find revoked tokens") @RequestParam boolean revoked) {
        return ResponseUtil.respondList(tokenService.getTokensByRevoked(revoked));
    }

    @Operation(summary = "Get tokens by used status", description = "Returns tokens based on whether they were used")
    @GetMapping("/used")
    public ResponseEntity<List<TokenResponseDTO>> getTokensByUsed(
            @Parameter(description = "True to find used tokens") @RequestParam boolean used) {
        return ResponseUtil.respondList(tokenService.getTokensByUsed(used));
    }

    @Operation(summary = "Update a token", description = "Updates a token's values given its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token updated"),
            @ApiResponse(responseCode = "400", description = "Invalid data"),
            @ApiResponse(responseCode = "404", description = "Token not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TokenResponseDTO> updateToken(
            @Parameter(description = "UUID of the token to update") @PathVariable UUID id,
            @Valid @RequestBody TokenUpdateRequestDTO request) {
        return ResponseEntity.ok(tokenService.updateToken(id, request));
    }

    @Operation(summary = "Delete token by ID", description = "Deletes a specific token by UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Token deleted"),
            @ApiResponse(responseCode = "404", description = "Token not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteToken(
            @Parameter(description = "UUID of the token to delete") @PathVariable UUID id) {
        tokenService.deleteToken(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Delete all tokens by user ID", description = "Deletes all tokens issued to a user")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tokens deleted"),
            @ApiResponse(responseCode = "404", description = "User not found or no tokens")
    })
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteTokensByUserId(
            @Parameter(description = "UUID of the user") @PathVariable UUID userId) {
        tokenService.deleteTokensByUserId(userId);
        return ResponseEntity.noContent().build();
    }
}