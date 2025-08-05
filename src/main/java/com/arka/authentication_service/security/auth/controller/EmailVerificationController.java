package com.arka.authentication_service.security.auth.controller;

import com.arka.authentication_service.security.auth.dto.request.EmailRecipientRequestDTO;
import com.arka.authentication_service.security.auth.dto.request.EmailVerificationRequestDTO;
import com.arka.authentication_service.security.auth.dto.response.EmailVerificationResponseDTO;
import com.arka.authentication_service.security.auth.service.IEmailVerificationService;
import com.arka.authentication_service.security.jwt.JwtService;
import com.arka.authentication_service.security.ratelimiter.impl.EmailRateLimiter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class EmailVerificationController {

    private final IEmailVerificationService emailVerificationService;
    private final EmailRateLimiter emailRateLimiter;
    private final JwtService jwtService;

    @Operation(summary = "Send email verification token", description = "Sends a JWT token to the user's email for verification purposes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Verification email sent successfully"),
            @ApiResponse(responseCode = "429", description = "Too many requests - rate limit exceeded"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PostMapping("/send-email-verification")
    public ResponseEntity<Void> sendEmailVerificationToken(@Valid @RequestBody EmailRecipientRequestDTO request){
        emailRateLimiter.check(request.getEmailRecipient());
        emailVerificationService.sendEmailVerificationToken(request);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Verify email token", description = "Verifies the JWT token sent to the user's email for account confirmation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email verification successful"),
            @ApiResponse(responseCode = "400", description = "Invalid or expired token"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - token verification failed")
    })
    @PostMapping("/verify-email-verification")
    public ResponseEntity<EmailVerificationResponseDTO> verifyEmailVerificationToken(@Valid @RequestBody EmailVerificationRequestDTO request){
        emailRateLimiter.check(jwtService.getUsernameFromToken(request.getToken()));
        EmailVerificationResponseDTO response = emailVerificationService.verifyEmailVerificationToken(request);
        return ResponseEntity.ok(response);
    }
}
