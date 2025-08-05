package com.arka.authentication_service.repository;

import com.arka.authentication_service.enums.PermissionType;
import com.arka.authentication_service.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    // To validate unique name
    boolean existsByName(PermissionType name);
    boolean existsByNameAndIdNot(PermissionType name, UUID id);

    // To get records through specific columns
    Optional<Permission> findByName(PermissionType name);
}
