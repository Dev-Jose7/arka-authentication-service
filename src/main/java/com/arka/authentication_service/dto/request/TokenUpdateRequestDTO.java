package com.arka.authentication_service.dto.request;

import com.arka.authentication_service.enums.TokenType;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class TokenUpdateRequestDTO {

    @Size(max = 512, message = "Token value must be at most 512 characters.")
    private String value;

    private TokenType type;
    private Boolean expired;
    private Boolean revoked;
    private Boolean used;
    private LocalDateTime expiresAt;
}