package com.arka.authentication_service.security.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@AllArgsConstructor
@Getter
@ToString
public class AuthResponseDTO {
    private String accessToken;
    private String refreshToken;
}
