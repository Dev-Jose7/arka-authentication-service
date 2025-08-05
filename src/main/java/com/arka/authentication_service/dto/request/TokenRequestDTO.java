package com.arka.authentication_service.dto.request;

import com.arka.authentication_service.enums.TokenType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@ToString
public class TokenRequestDTO {

    @NotBlank(message = "Token value cannot be blank.")
    @Size(max = 512, message = "Token value must be at most 512 characters.")
    private String value;

    @NotNull(message = "User ID is required.")
    private UUID userId;

    @NotNull(message = "Token type is required.")
    private TokenType type;

    @NotNull(message = "Token expiration is required.")
    @Future(message = "Expiration date must be in the future.")
    private LocalDateTime expiresAt;
}