package com.jnet.identity_access.security.auth.dto;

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
