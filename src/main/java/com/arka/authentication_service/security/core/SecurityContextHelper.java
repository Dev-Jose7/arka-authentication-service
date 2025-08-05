package com.arka.authentication_service.security.core;

import com.arka.authentication_service.security.user.UserDetailsImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

@Slf4j
public final class SecurityContextHelper {

    private SecurityContextHelper(){
        throw new UnsupportedOperationException("Utility class should not be instantiated");
    }

    /**
     * Return the current Authentication object from the SecurityContextHolder.
     */
    public static Authentication getAuthentication(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.debug("Authentication retrieved from SecurityContext: {}", authentication);
        return authentication;
    }

    /**
     * Return username (email) of the authenticated user.
     */
    public static String getCurrentUsername(){
        return Optional.ofNullable(getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getName)
                .orElse(null);
    }

    /**
     * Return the UserDetailsImpl of the authenticated user, if present.
     */
    public static UserDetailsImpl getCurrentUserDetails(){
        return Optional.ofNullable(getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal)
                .filter(UserDetailsImpl.class::isInstance)
                .map(UserDetailsImpl.class::cast)
                .orElse(null);
    }

    /**
     * Return the authorities (roles and permission) of the authenticated user.
     */
    public static Collection<? extends GrantedAuthority> getAuthorities(){
        Authentication auth = getAuthentication();
        return auth != null ? auth.getAuthorities() : Collections.emptyList();
    }

    /**
     * Check if the authenticated user has a specified role.
     * Example: hasRole("ADMIN") will search "ROLE_ADMIN"
     */
    public static boolean hasRole(String role){
        String fullRole = "ROLE_" + role;
        return getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(fullRole));
    }

    /**
     * Check if the authenticated user has a specified permission
     * Example: hasPermission("READ_USER")
     */
    public static boolean hasPermission(String permission){
        return getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals(permission));
    }

}