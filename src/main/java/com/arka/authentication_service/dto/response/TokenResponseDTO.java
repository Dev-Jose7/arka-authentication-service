package com.arka.authentication_service.dto.response;

import com.arka.authentication_service.enums.TokenType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@Getter
@ToString
public class TokenResponseDTO {

    private UUID id;
    private String value;
    private UserResponseDTO user;
    private TokenType type;
    private boolean expired;
    private boolean revoked;
    private boolean used;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
