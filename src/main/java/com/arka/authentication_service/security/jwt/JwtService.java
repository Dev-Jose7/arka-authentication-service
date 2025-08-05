package com.arka.authentication_service.security.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.arka.authentication_service.enums.TokenType;
import com.arka.authentication_service.security.user.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${security.jwt.key.private}")
    private String key;

    @Value("${security.jwt.user.generator}")
    private String user;

    @Value("${security.jwt.expiration}")
    private Long expiration;

    private static final Long REFRESH_TOKEN_EXPIRATION = 604800000L;
    private static final Long EMAIL_VERIFICATION_TOKEN_EXPIRATION = (long) (15 * 60 * 1000);
    private static final Long PASSWORD_RESET_TOKEN_EXPIRATION = (long) (15 * 60 * 1000);

    private Algorithm getAlgorithm(){
        return Algorithm.HMAC256(this.key);
    }

    private String getUsernameAuthenticated(Authentication authentication){
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userDetails.getUsername();
    }

    public String createAccessToken(Authentication authentication){
        Instant now = Instant.now();

        String username = getUsernameAuthenticated(authentication);
        List<String> authorities = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return JWT.create()
                .withIssuer(this.user)
                .withSubject(username)
                .withClaim("authorities", authorities)
                .withIssuedAt(now)
                .withExpiresAt(now.plusMillis(this.expiration))
                .withJWTId(UUID.randomUUID().toString())
                .withNotBefore(now)
                .sign(getAlgorithm());
    }

    public String createRefreshToken(Authentication authentication){
        Instant now = Instant.now();

        String username = getUsernameAuthenticated(authentication);

        return JWT.create()
                .withIssuer(this.user)
                .withSubject(username)
                .withIssuedAt(now)
                .withExpiresAt(now.plusMillis(REFRESH_TOKEN_EXPIRATION))
                .withJWTId(UUID.randomUUID().toString())
                .sign(getAlgorithm());

    }

    public String createEmailVerificationToken(String email){
        Instant now = Instant.now();

        return JWT.create()
                .withIssuer(this.user)
                .withSubject(email)
                .withIssuedAt(now)
                .withNotBefore(now)
                .withExpiresAt(now.plusMillis(EMAIL_VERIFICATION_TOKEN_EXPIRATION))
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("type", TokenType.VERIFICATION_EMAIL.toString())
                .sign(getAlgorithm());
    }

    public String createPasswordResetToken(String email){
        Instant now = Instant.now();

        return JWT.create()
                .withIssuer(this.user)
                .withSubject(email)
                .withIssuedAt(now)
                .withNotBefore(now)
                .withExpiresAt(now.plusMillis(PASSWORD_RESET_TOKEN_EXPIRATION))
                .withJWTId(UUID.randomUUID().toString())
                .withClaim("type", TokenType.PASSWORD_RESET.toString())
                .sign(getAlgorithm());
    }

    public DecodedJWT validateToken(String token){
        try{
            JWTVerifier verifier = JWT.require(getAlgorithm())
                    .withIssuer(this.user)
                    .acceptLeeway(5)
                    .build();

            return verifier.verify(token);
        } catch (JWTVerificationException ex) {
            throw new JWTVerificationException("Invalid token: " + ex.getMessage(), ex);
        }
    }

    public Instant getExpirationFromToken(String token) {
        return extractExpiration(JWT.decode(token));
    }

    public String getUsernameFromToken(String token) {
        return extractUsername(JWT.decode(token));
    }

    public Instant extractExpiration(DecodedJWT decodedJWT) {
        return decodedJWT.getExpiresAt().toInstant();
    }

    public String extractUsername(DecodedJWT decodedJWT){
        return decodedJWT.getSubject();
    }

    public List<String> extractAuthorities(DecodedJWT decodedJWT){
        Claim authorities = decodedJWT.getClaim("authorities");
        if (authorities.isNull()) return List.of();
        return authorities.asList(String.class);
    }

    public Claim getSpecificClaim(DecodedJWT decodedJWT, String claimName){
        return decodedJWT.getClaim(claimName);
    }

    public Map<String, Claim> getClaims(DecodedJWT decodedJWT){
        return decodedJWT.getClaims();
    }
}
