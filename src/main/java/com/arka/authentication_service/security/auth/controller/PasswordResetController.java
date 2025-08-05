package com.arka.authentication_service.security.auth.controller;

import com.arka.authentication_service.security.auth.dto.request.EmailRecipientRequestDTO;
import com.arka.authentication_service.security.auth.dto.request.EmailVerificationRequestDTO;
import com.arka.authentication_service.security.auth.dto.response.EmailVerificationResponseDTO;
import com.arka.authentication_service.security.auth.service.IPasswordResetService;
import com.arka.authentication_service.security.jwt.JwtService;
import com.arka.authentication_service.security.ratelimiter.impl.EmailRateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class PasswordResetController {

    private final IPasswordResetService passwordResetService;
    private final EmailRateLimiter emailRateLimiter;
    private final JwtService jwtService;

    @Operation(
            summary = "Send password reset email",
            description = "Sends an email with a token to reset the password. Rate-limited by email address."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password reset email sent successfully"),
            @ApiResponse(responseCode = "429", description = "Too many requests"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "A password reset token was already sent")
    })
    @PostMapping("/send-password-reset")
    public ResponseEntity<Void> sendPasswordResetToken(@Valid @RequestBody EmailRecipientRequestDTO request){
        emailRateLimiter.check(request.getEmailRecipient());
        passwordResetService.sendPasswordResetToken(request);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Confirm password reset token",
            description = "Verifies the password reset token and marks it as confirmed. This does not change the password yet."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password reset token successfully verified"),
            @ApiResponse(responseCode = "400", description = "Invalid or expired token"),
            @ApiResponse(responseCode = "401", description = "Authentication failed"),
            @ApiResponse(responseCode = "429", description = "Too many requests")
    })
    @PostMapping("/confirm-password-reset")
    public ResponseEntity<EmailVerificationResponseDTO> confirmPasswordResetToken(@Valid @RequestBody EmailVerificationRequestDTO request){
        emailRateLimiter.check(jwtService.getUsernameFromToken(request.getToken()));
        EmailVerificationResponseDTO response = passwordResetService.confirmPasswordResetToken(request);
        return ResponseEntity.ok(response);
    }
}
