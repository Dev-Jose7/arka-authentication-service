package com.arka.authentication_service.security.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class RefreshRequestDTO {

    @NotBlank(message = "Refresh token cannot be blank.")
    private String refreshToken;
}
