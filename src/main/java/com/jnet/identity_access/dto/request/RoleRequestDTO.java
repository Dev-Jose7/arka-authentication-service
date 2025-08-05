package com.jnet.identity_access.dto.request;

import com.jnet.identity_access.enums.PermissionType;
import com.jnet.identity_access.enums.RoleType;
import com.jnet.identity_access.model.Permission;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

@Getter
@Setter
@ToString
public class RoleRequestDTO {

    @NotNull(message = "Role type is required.")
    @Schema(
            description = "Type of role. Must be one of: USER, ADMIN, DEV, SUPER_ADMIN.",
            example = "USER",
            required = true
    )
    private RoleType name;

    private Set<PermissionType> permissions;
}
