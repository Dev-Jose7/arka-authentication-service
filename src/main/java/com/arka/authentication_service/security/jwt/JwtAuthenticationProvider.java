package com.arka.authentication_service.security.jwt;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.arka.authentication_service.enums.TokenType;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.model.Token;
import com.arka.authentication_service.repository.TokenRepository;
import com.arka.authentication_service.security.user.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationProvider implements AuthenticationProvider {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final TokenRepository tokenRepository;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String token = (String) authentication.getCredentials();
        log.debug("Starting JWT authentication process with token: {}", token);

        DecodedJWT tokenDecoded = validateTokenJwt(token);
        Token tokenEntity = validateTokenEntity(token, tokenDecoded);

        String email = extractEmail(tokenDecoded);
        UserDetailsImpl userDetails = loadUserDetails(email, tokenEntity);

        Collection<? extends GrantedAuthority> authorities = extractAuthorities(tokenDecoded, tokenEntity, userDetails);

        checkUserStatus(userDetails);
        validateTokenOwner(userDetails, tokenEntity);

        log.info("Successfully authenticated user '{}'", userDetails.getUsername());
        return new JwtAuthenticationToken(userDetails, authorities, token);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return JwtAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private Token getTokenOrException(String value) {
        return tokenRepository.findByValue(value)
                .orElseThrow(() -> {
                    log.warn("Token not found in database: {}", value);
                    return new ResourceNotFoundException("Token not found in the database.");
                });
    }

    private DecodedJWT validateTokenJwt(String token) {
        try {
            log.debug("Validating JWT token...");
            return jwtService.validateToken(token);
        } catch (JWTVerificationException ex) {
            log.warn("Invalid or expired JWT token: {}", ex.getMessage());
            try {
                Token tokenEntity = getTokenOrException(token);
                tokenEntity.setExpired(true);
                tokenRepository.save(tokenEntity);
                log.info("Token marked as expired in DB. Token ID: {}, User: {}", tokenEntity.getId(), tokenEntity.getUser().getEmail());
            } catch (ResourceNotFoundException e) {
                log.info("Token not found in DB when trying to mark as expired: {}", token);
            }
            throw new BadCredentialsException("The JWT is invalid or expired.");
        }
    }

    private Token validateTokenEntity(String value, DecodedJWT decodeJwt) {
        Token token = getTokenOrException(value);

        if (token.isExpired()) {
            log.warn("Token is marked as expired in DB. Token ID: {}", token.getId());
            throw new BadCredentialsException("This token is already expired.");
        }

        if (token.isRevoked()) {
            log.warn("Token is marked as revoked. Token ID: {}", token.getId());
            throw new BadCredentialsException("This token has been revoked.");
        }

        LocalDateTime expectedExpiration = toLocalDateTime(jwtService.extractExpiration(decodeJwt));
        if (!token.getExpiresAt().equals(expectedExpiration)) {
            log.warn("Token expiration mismatch. DB: {}, JWT: {}", token.getExpiresAt(), expectedExpiration);
            throw new BadCredentialsException("Token expiration time does not match.");
        }

        if (!token.isUsed()) {
            token.setUsed(true);
            tokenRepository.save(token);
            log.info("Token marked as used. Token ID: {}", token.getId());
        }

        return token;
    }

    private String extractEmail(DecodedJWT tokenDecoded) {
        String email = jwtService.extractUsername(tokenDecoded);
        if (email == null || email.isBlank()) {
            log.warn("JWT token does not contain a username.");
            throw new BadCredentialsException("Token does not contain a valid username.");
        }
        return email;
    }

    private Collection<? extends GrantedAuthority> extractAuthorities(
            DecodedJWT tokenDecoded, Token tokenEntity, UserDetailsImpl userDetails) {

        List<String> tokenAuthorities = Optional.ofNullable(jwtService.extractAuthorities(tokenDecoded))
                        .orElse(List.of());

        if (tokenEntity.getType() == TokenType.ACCESS && tokenAuthorities.isEmpty()) {
            log.warn("ACCESS token does not contain authorities.");
            throw new BadCredentialsException("ACCESS token must contain at least one authority.");
        }

        if (tokenEntity.getType() == TokenType.REFRESH) {
            log.debug("Using authorities from user details for REFRESH token.");
            return userDetails.getAuthorities();
        }

        return tokenAuthorities.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    private UserDetailsImpl loadUserDetails(String email, Token token) {
        try {
            log.debug("Loading user details for email: {}", email);
            return (UserDetailsImpl) userDetailsService.loadUserByUsername(email);
        } catch (UsernameNotFoundException ex) {
            token.setExpired(true);
            tokenRepository.save(token);
            log.warn("User not found with email: {}", email);
            throw ex;
        }
    }

    private void checkUserStatus(UserDetailsImpl userDetails) {
        if (!userDetails.isEnabled()) {
            log.warn("User is disabled: {}", userDetails.getEmail());
            throw new DisabledException("User account is disabled.");
        }
        if (!userDetails.isAccountNonExpired()) {
            log.warn("User account is expired: {}", userDetails.getEmail());
            throw new AccountExpiredException("User account is expired.");
        }
        if (!userDetails.isAccountNonLocked()) {
            log.warn("User account is locked: {}", userDetails.getEmail());
            throw new LockedException("User account is locked.");
        }
        if (!userDetails.isCredentialsNonExpired()) {
            log.warn("User credentials are expired: {}", userDetails.getEmail());
            throw new CredentialsExpiredException("User credentials are expired.");
        }
    }

    private void validateTokenOwner(UserDetailsImpl userDetails, Token tokenEntity) {
        String tokenEmail = tokenEntity.getUser().getEmail();
        String userEmail = userDetails.getEmail();

        if (!tokenEmail.equals(userEmail)) {
            log.warn("Token email mismatch. Token: {}, User: {}", tokenEmail, userEmail);
            throw new BadCredentialsException("The token does not belong to the authenticated user.");
        }
    }

    private LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
