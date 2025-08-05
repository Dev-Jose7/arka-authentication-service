package com.jnet.identity_access.security.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@ToString
public class EmailVerificationResponseDTO {
    private String message;
    private LocalDateTime verifiedAt;
}
