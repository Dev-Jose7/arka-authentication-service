package com.arka.authentication_service.security.auth.service.impl;

import com.arka.authentication_service.enums.TokenType;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.model.Token;
import com.arka.authentication_service.model.User;
import com.arka.authentication_service.repository.UserRepository;
import com.arka.authentication_service.security.auth.dto.request.EmailRecipientRequestDTO;
import com.arka.authentication_service.security.auth.dto.request.EmailVerificationRequestDTO;
import com.arka.authentication_service.security.auth.dto.response.EmailVerificationResponseDTO;
import com.arka.authentication_service.security.auth.service.IPasswordResetService;
import com.arka.authentication_service.security.email.service.impl.PasswordResetSender;
import com.arka.authentication_service.security.exception.EmailAlreadySentException;
import com.arka.authentication_service.security.jwt.JwtAuthenticationToken;
import com.arka.authentication_service.security.jwt.JwtService;
import com.arka.authentication_service.service.ITokenService;
import com.arka.authentication_service.util.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@Slf4j
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements IPasswordResetService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordResetSender passwordResetSender;
    private final AuthenticationManager authenticationManager;
    private final ITokenService tokenService;

    @Value("${CLIENT_PASSWORD_RESET}")
    private String resetUrl;

    @Value("${CLIENT_PASSWORD_RESET_PATH}")
    private String resetPath;

    @Async
    @Override
    public void sendPasswordResetToken(EmailRecipientRequestDTO request) {
        try {
            User userEntity = userRepository.findByEmailIgnoreCase(request.getEmailRecipient())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found."));

            if (tokenService.existsTokenPasswordReset(userEntity.getId())) {
                log.warn("Password reset already sent: {}", request.getEmailRecipient());
                throw new EmailAlreadySentException("Password reset already sent");
            }

            log.info("Request to send password reset token to {}", request.getEmailRecipient());
            String token = jwtService.createPasswordResetToken(request.getEmailRecipient());

            tokenService.createToken(
                    token,
                    userEntity,
                    TokenType.PASSWORD_RESET,
                    DateUtil.toLocalDateTime(jwtService.getExpirationFromToken(token)));

            String verifyUrl = resetUrl + resetPath + "?token=" + token;
            passwordResetSender.createMail(request.getEmailRecipient(), verifyUrl);

            log.info("Password reset token sent to {}", request.getEmailRecipient());
        } catch (Exception ex) {
            log.error("Error while sending password reset token to {}: {}", request.getEmailRecipient(), ex.getMessage());
            throw ex;
        }
    }

    @Override
    public EmailVerificationResponseDTO confirmPasswordResetToken(EmailVerificationRequestDTO request) {
        try {
            log.info("Request to password reset with token {}", request.getToken());

            Authentication authentication = authenticationManager.authenticate(
                    new JwtAuthenticationToken(request.getToken())
            );

            String token = (String) authentication.getCredentials();
            Token tokenEntity = tokenService.getTokenByValue(token);

            if (tokenEntity.getType() != TokenType.PASSWORD_RESET){
                log.error("Invalid token type received for password reset: {}", tokenEntity.getType());
                throw new BadCredentialsException("Invalid token type");
            }

            if (tokenEntity.getUser() == null) {
                log.error("User associated with the token not found: {}", token);
                throw new IllegalStateException("User associated with the token not found");
            }

            tokenService.updateToken(tokenEntity, tokenEntity.isExpired(), true, tokenEntity.isUsed());
            log.info("Password reset token successfully verified for user: {}", authentication.getPrincipal());

            return new EmailVerificationResponseDTO("Password reset verified successfully", LocalDateTime.now());
        } catch (AuthenticationException ex) {
            log.error("Authentication failed for password reset with token {}: {}", request.getToken(), ex.getMessage());
            throw new BadCredentialsException("Authentication failed: " + ex.getMessage(), ex);
        }
    }
}
