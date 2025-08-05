package com.arka.authentication_service.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UserRequestDTO {

    @NotBlank(message = "First name cannot be blank.")
    @Size(min = 2, max = 255, message = "First name must be between 2 and 255 characters.")
    private String firstName;

    @NotBlank(message = "Last name cannot be blank.")
    @Size(min = 2, max = 255, message = "Last name must be between 2 and 255 characters.")
    private String lastName;

    @NotBlank(message = "Email cannot be blank.")
    @Email(message = "Email must be valid.")
    private String email;

    @NotBlank(message = "Password cannot be blank.")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,64}$",
            message = "The password must be at least 8 characters and include at least one uppercase letter, one lowercase letter, one number, and one special character.")
    @Size(min = 8, message = "Password cannot be less than 8 characters.")
    private String password;
}
