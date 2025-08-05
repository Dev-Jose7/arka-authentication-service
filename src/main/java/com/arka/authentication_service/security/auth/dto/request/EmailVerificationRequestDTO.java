package com.arka.authentication_service.security.auth.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class EmailVerificationRequestDTO {

    @NotNull(message = "Token cannot be null")
    private String token;
}
