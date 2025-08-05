package com.arka.authentication_service.dto.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UserPasswordResetRequestDTO {
    private String newPassword;
}
