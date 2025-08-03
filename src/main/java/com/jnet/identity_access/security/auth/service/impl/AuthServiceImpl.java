package com.jnet.identity_access.security.auth.service.impl;

import com.jnet.identity_access.security.auth.dto.AuthRequestDTO;
import com.jnet.identity_access.security.auth.dto.AuthResponseDTO;
import com.jnet.identity_access.security.auth.service.IAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements IAuthService {

    private final AuthenticationManager authenticationManager;

    @Override
    public AuthResponseDTO authentication(AuthRequestDTO request) {
        try{
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            return new AuthResponseDTO("Authentication successful");
        } catch (AuthenticationException ex) {
            log.warn("Authentication failed for email {}: {}", request.getEmail(), ex.getMessage());
            throw ex;
        }
    }
}
