package com.arka.authentication_service.repository;

import com.arka.authentication_service.enums.RoleType;
import com.arka.authentication_service.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    // To validate unique name
    boolean existsByName(RoleType name);
    boolean existsByNameAndIdNot(RoleType name, UUID id);

    // To get records through specific columns
    Optional<Role> findByName(RoleType name);
}
