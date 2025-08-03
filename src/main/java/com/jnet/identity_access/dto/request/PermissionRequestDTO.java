package com.jnet.identity_access.dto.request;

import com.jnet.identity_access.enums.PermissionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PermissionRequestDTO {

    @NotNull(message = "Permission type is required.")
    @Schema(
            description = "Type of permission. Must be one of: CREATE, READ, UPDATE, DELETE.",
            example = "READ",
            required = true
    )
    private PermissionType name;
}
