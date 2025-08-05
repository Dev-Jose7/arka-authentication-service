package com.jnet.identity_access.dto.response;

import com.jnet.identity_access.enums.PermissionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@Getter
@ToString
public class PermissionResponseDTO {
    private UUID id;
    private PermissionType name;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
