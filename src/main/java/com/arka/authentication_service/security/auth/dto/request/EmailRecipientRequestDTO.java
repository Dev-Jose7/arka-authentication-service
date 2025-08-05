package com.arka.authentication_service.security.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class EmailRecipientRequestDTO {
    @Email(message = "Enter a valid email")
    @NotBlank(message = "Email cannot blank")
    private String emailRecipient;
}
