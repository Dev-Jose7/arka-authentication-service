package com.arka.authentication_service.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationManager authenticationManager;
    private static final String TOKEN_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = extractToken(request);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            authenticateRequest(token);
        } catch (Exception ex) {
            log.warn("JWT authentication failed for {} {}: {}", request.getMethod(), request.getRequestURI(), ex.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request){
        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith(TOKEN_PREFIX)) return null;

        String token = authHeader.substring(TOKEN_PREFIX.length());
        if (token.isBlank()) return null;

        log.debug("Extracted JWT token for request: {} {}", request.getMethod(), request.getRequestURI());
        return token;
    }

    private void authenticateRequest(String token){
        JwtAuthenticationToken jwtAuthenticationToken = new JwtAuthenticationToken(token);

        Authentication authenticated = authenticationManager.authenticate(jwtAuthenticationToken);

        if (authenticated instanceof JwtAuthenticationToken jwtToken){
            SecurityContextHolder.getContext().setAuthentication(jwtToken);
            log.debug("Successfully authenticated JWT for principal: {}", jwtToken.getPrincipal());
        }
    }
}
