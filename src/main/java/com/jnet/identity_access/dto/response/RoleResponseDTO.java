package com.jnet.identity_access.dto.response;

import com.jnet.identity_access.enums.RoleType;
import com.jnet.identity_access.model.Permission;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
@Getter
@ToString
public class RoleResponseDTO {
    private UUID id;
    private RoleType name;
    private List<PermissionResponseDTO> permissions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
