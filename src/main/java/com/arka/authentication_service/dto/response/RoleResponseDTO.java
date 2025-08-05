package com.arka.authentication_service.dto.response;

import com.arka.authentication_service.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;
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
