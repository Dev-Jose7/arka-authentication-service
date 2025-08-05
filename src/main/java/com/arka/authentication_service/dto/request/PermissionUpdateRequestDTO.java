package com.arka.authentication_service.dto.request;

import com.arka.authentication_service.enums.PermissionType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionUpdateRequestDTO {

    @Schema(
            description = "Type of permission. Must be one of: CREATE, READ, UPDATE, DELETE.",
            example = "READ"
    )
    private PermissionType name;
}