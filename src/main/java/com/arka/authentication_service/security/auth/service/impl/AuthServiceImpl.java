package com.arka.authentication_service.security.auth.service.impl;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.arka.authentication_service.enums.TokenType;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.model.Token;
import com.arka.authentication_service.model.User;
import com.arka.authentication_service.repository.TokenRepository;
import com.arka.authentication_service.repository.UserRepository;
import com.arka.authentication_service.security.auth.dto.request.AuthRequestDTO;
import com.arka.authentication_service.security.auth.dto.response.AuthResponseDTO;
import com.arka.authentication_service.security.auth.dto.request.RefreshRequestDTO;
import com.arka.authentication_service.security.auth.service.IAuthService;
import com.arka.authentication_service.security.exception.EmailNotVerifiedException;
import com.arka.authentication_service.security.jwt.JwtAuthenticationToken;
import com.arka.authentication_service.security.jwt.JwtService;
import com.arka.authentication_service.security.user.UserDetailsImpl;
import com.arka.authentication_service.security.user.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtService jwtService;
    private final TokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Override
    public AuthResponseDTO authentication(AuthRequestDTO request) {
        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            User user = userDetailsService.getUserByEmail(userDetails.getEmail());

            if (!user.isEmailVerified()) {
                throw new EmailNotVerifiedException("Email address not verified");
            }

            SecurityContextHolder.getContext().setAuthentication(authentication);
            updateLoginTimestamps((UserDetailsImpl) authentication.getPrincipal());

            return generateTokens(authentication);

        } catch (AuthenticationException ex) {
            log.warn("Authentication failed for email {}: {}", request.getEmail(), ex.getMessage());
            throw ex;
        }
    }

    @Override
    public AuthResponseDTO refreshToken(RefreshRequestDTO request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new JwtAuthenticationToken(request.getRefreshToken())
            );

            String token = (String) authentication.getCredentials();
            Token tokenEntity = getTokenOrException(token);

            if (tokenEntity.getType() != TokenType.REFRESH) {
                log.warn("Attempt to refresh using a non-refresh token: {}", token);
                throw new BadCredentialsException("Invalid token type for refresh.");
            }

            revokeToken(tokenEntity);
            log.info("Refresh token revoked: {}", tokenEntity);

            SecurityContextHolder.getContext().setAuthentication(authentication);

            return generateTokens(authentication);

        } catch (AuthenticationException ex) {
            log.warn("Failed to refresh token: {}", ex.getMessage());
            throw ex;
        }
    }

    @Override
    public void logout(RefreshRequestDTO request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadCredentialsException("No authenticated user found.");
        }

        String access = (String) authentication.getCredentials();
        String refresh = request.getRefreshToken();

        try {
            jwtService.validateToken(refresh);
        } catch (JWTVerificationException ex) {
            log.warn("Refresh token failed JWT verification: {}", ex.getMessage());
            throw new BadCredentialsException("Refresh token is invalid");
        }

        Token tokenAccessEntity = getTokenOrException(access);
        Token tokenRefreshEntity = getTokenOrException(refresh);

        if (!tokenAccessEntity.getUser().getId().equals(tokenRefreshEntity.getUser().getId())) {
            log.warn("Mismatch between access and refresh token ownership");
            throw new BadCredentialsException("Token ownership mismatch");
        }

        revokeToken(tokenAccessEntity);
        revokeToken(tokenRefreshEntity);
        log.info("Tokens revoked for logout: Access: {}, Refresh: {}", tokenAccessEntity, tokenRefreshEntity);
    }

    private AuthResponseDTO generateTokens(Authentication authentication){
        String access = jwtService.createAccessToken(authentication);
        String refresh = jwtService.createRefreshToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userDetailsService.getUserByEmail(userDetails.getEmail());

        saveToken(access, user, TokenType.ACCESS, toLocalDateTime(jwtService.getExpirationFromToken(access)));
        saveToken(refresh, user, TokenType.REFRESH, toLocalDateTime(jwtService.getExpirationFromToken(refresh)));

        return new AuthResponseDTO(access, refresh);
    }

    private Token getTokenOrException(String value){
        return tokenRepository.findByValue(value)
                .orElseThrow(() -> {
                    log.warn("Token not found in database: {}", value);
                    return new ResourceNotFoundException("Token not found");
                });
    }

    private User getUserOrException(String email){
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    log.warn("User not found in database: {}", email);
                    return new ResourceNotFoundException("User not found");
                });
    }

    private void updateLoginTimestamps(UserDetailsImpl userDetails){
        User userEntity = getUserOrException(userDetails.getUsername());

        userEntity.setPreviousLogin(userEntity.getLastLogin());
        userEntity.setLastLogin(LocalDateTime.now());
        userRepository.save(userEntity);
    }

    private void saveToken(String tokenValue, User user, TokenType type, LocalDateTime expiration){
        Token token = new Token();
        token.setValue(tokenValue);
        token.setUser(user);
        token.setType(type);
        token.setExpiresAt(expiration);

        tokenRepository.save(token);
    }

    private void revokeToken(Token token) {
        token.setRevoked(true);
        tokenRepository.save(token);
    }

    private LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }

}
