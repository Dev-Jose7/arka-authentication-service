package com.arka.authentication_service.dto.request;

import com.arka.authentication_service.enums.PermissionType;
import com.arka.authentication_service.enums.RoleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Set;

@Getter
@Setter
@ToString
public class RoleUpdateRequestDTO {

    @Schema(
            description = "Type of role. Must be one of: USER, ADMIN, DEV, SUPER_ADMIN.",
            example = "USER"
    )
    private RoleType name;

    private Set<PermissionType> permissions;
}
