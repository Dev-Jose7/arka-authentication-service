package com.jnet.identity_access.dto.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UserPasswordResetRequestDTO {
    private String newPassword;
}
