package com.jnet.identity_access.dto.request;

import com.jnet.identity_access.enums.PermissionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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