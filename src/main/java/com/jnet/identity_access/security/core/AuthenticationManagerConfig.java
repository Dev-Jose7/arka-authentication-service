package com.jnet.identity_access.security.core;

import com.jnet.identity_access.security.jwt.JwtAuthenticationProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;

import java.util.List;

@Configuration
public class AuthenticationManagerConfig {

    private final AuthenticationProvider daoAuthenticationProvider;
    private final JwtAuthenticationProvider jwtAuthenticationProvider;

    public AuthenticationManagerConfig(
            @Qualifier("authenticationProvider") AuthenticationProvider daoAuthenticationProvider,
            @Qualifier("jwtAuthenticationProvider") JwtAuthenticationProvider jwtAuthenticationProvider) {
        this.daoAuthenticationProvider = daoAuthenticationProvider;
        this.jwtAuthenticationProvider = jwtAuthenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        return new ProviderManager(
                List.of(jwtAuthenticationProvider,
                        daoAuthenticationProvider)
        );
    }
}

