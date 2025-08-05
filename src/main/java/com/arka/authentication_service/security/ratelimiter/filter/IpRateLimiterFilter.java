package com.arka.authentication_service.security.ratelimiter.filter;

import com.arka.authentication_service.security.ratelimiter.impl.IpRateLimiter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class IpRateLimiterFilter extends OncePerRequestFilter {

    private final IpRateLimiter ipRateLimiter;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clientIp = extractClientIp(request);

        try {
            ipRateLimiter.check(clientIp);
            filterChain.doFilter(request, response);
        } catch (Exception ex) {
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            response.sendError(429, ex.getMessage());
        }

    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        return forwarded != null ? forwarded.split(",")[0] : request.getRemoteAddr();
    }
}
