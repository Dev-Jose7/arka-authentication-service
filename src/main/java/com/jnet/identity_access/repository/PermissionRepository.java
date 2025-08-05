package com.jnet.identity_access.repository;

import com.jnet.identity_access.enums.PermissionType;
import com.jnet.identity_access.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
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
