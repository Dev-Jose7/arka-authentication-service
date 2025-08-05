package com.arka.authentication_service.security.auth.service.impl;

import com.arka.authentication_service.enums.TokenType;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.repository.UserRepository;
import com.arka.authentication_service.security.auth.dto.response.EmailVerificationResponseDTO;
import com.arka.authentication_service.security.email.service.impl.VerificationEmailSender;
import com.arka.authentication_service.security.exception.EmailAlreadySentException;
import com.arka.authentication_service.security.exception.EmailAlreadyVerifiedException;
import com.arka.authentication_service.model.Token;
import com.arka.authentication_service.model.User;
import com.arka.authentication_service.security.auth.dto.request.EmailRecipientRequestDTO;
import com.arka.authentication_service.security.auth.dto.request.EmailVerificationRequestDTO;
import com.arka.authentication_service.security.auth.service.IEmailVerificationService;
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
public class EmailVerificationServiceImpl implements IEmailVerificationService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final VerificationEmailSender verificationEmailSender;
    private final AuthenticationManager authenticationManager;
    private final ITokenService tokenService;

    @Value("${CLIENT_VERIFY_EMAIL}")
    private String verificationUrl;

    @Value("${CLIENT_VERIFY_EMAIL_PATH}")
    private String verificationPath;

    @Async
    @Override
    public void sendEmailVerificationToken(EmailRecipientRequestDTO request) {
        try {
            User userEntity = userRepository.findByEmailIgnoreCase(request.getEmailRecipient())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found."));

            if (tokenService.existsTokenVerifyEmail(userEntity.getId())) {
                log.warn("Email already verified: {}", request.getEmailRecipient());
                throw new EmailAlreadySentException("Email already sent");
            }

            if (userEntity.isEmailVerified()) {
                log.warn("Email already verified: {}", request.getEmailRecipient());
                throw new EmailAlreadyVerifiedException("Email " + request.getEmailRecipient()  + " already validated");
            }

            log.info("Request to send email verification token to {}", request.getEmailRecipient());
            String token = jwtService.createEmailVerificationToken(request.getEmailRecipient());

            tokenService.createToken(
                    token,
                    userEntity,
                    TokenType.VERIFICATION_EMAIL,
                    DateUtil.toLocalDateTime(jwtService.getExpirationFromToken(token)));

            String verifyUrl = verificationUrl + verificationPath + "?token=" + token;
            verificationEmailSender.createMail(request.getEmailRecipient(), verifyUrl);

            log.info("Email verification token sent to {}", request.getEmailRecipient());
        } catch (Exception ex) {
            log.error("Error while sending email verification token to {}: {}", request.getEmailRecipient(), ex.getMessage());
            throw ex;
        }
    }

    @Override
    public EmailVerificationResponseDTO verifyEmailVerificationToken(EmailVerificationRequestDTO request) {
        try {
            log.info("Request to verify email with token {}", request.getToken());

            Authentication authentication = authenticationManager.authenticate(
                    new JwtAuthenticationToken(request.getToken())
            );

            String token = (String) authentication.getCredentials();
            Token tokenEntity = tokenService.getTokenByValue(token);

            if (tokenEntity.getType() != TokenType.VERIFICATION_EMAIL){
                log.error("Invalid token type received for email verification: {}", tokenEntity.getType());
                throw new BadCredentialsException("Invalid token type");
            }

            User userEntity = tokenEntity.getUser();
            if (userEntity == null) {
                log.error("User associated with the token not found: {}", token);
                throw new IllegalStateException("User associated with the token not found");
            }

            if (userEntity.isEmailVerified()) {
                log.warn("Email already verified for user: {}", userEntity.getEmail());
                throw new EmailAlreadyVerifiedException(userEntity.getEmail());
            }

            tokenService.updateToken(tokenEntity, tokenEntity.isExpired(), true, tokenEntity.isUsed());
            userEntity.setEmailVerified(true);
            userRepository.save(userEntity);

            log.info("Email successfully verified for user: {}", userEntity.getEmail());

            return new EmailVerificationResponseDTO("Email verified successfully", LocalDateTime.now());
        } catch (AuthenticationException ex) {
            log.error("Authentication failed for email verification with token {}: {}", request.getToken(), ex.getMessage());
            throw new BadCredentialsException("Authentication failed: " + ex.getMessage(), ex);
        }
    }
}
