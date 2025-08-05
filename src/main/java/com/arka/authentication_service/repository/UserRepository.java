package com.arka.authentication_service.repository;

import com.arka.authentication_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // To validate unique email addresses.
    boolean existsByEmailIgnoreCase(String email); // for create
    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id); // for update

    // To get records through specific columns
    Optional<User> findByEmailIgnoreCase(String email);
    List<User> findAllByEnabledTrue();

    // To get records by column that contains a value equal to or similar to the one provided.
    List<User> findAllByFirstNameContainingIgnoreCase(String firstName);
    List<User> findAllByLastNameContainingIgnoreCase(String lastName);
    List<User> findAllByEmailContainingIgnoreCase(String email);
}
