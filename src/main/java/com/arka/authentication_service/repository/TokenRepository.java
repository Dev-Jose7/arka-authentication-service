package com.arka.authentication_service.repository;

import com.arka.authentication_service.enums.TokenType;
import com.arka.authentication_service.model.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TokenRepository extends JpaRepository<Token, UUID> {

    // To validate unique value
    boolean existsByValue(String value);
    boolean existsByValueAndIdNot(String value, UUID id);

    // To get records through specific columns
    Optional<Token> findByValue(String value);
    List<Token> findAllByType(TokenType type);
    List<Token> findAllByUserId(UUID id);
    List<Token> findAllByExpired(boolean expired);
    List<Token> findAllByRevoked(boolean revoked);
    List<Token> findAllByUsed(boolean used);
    List<Token> findAllByUserIdAndExpiredFalseAndRevokedFalse(UUID userId);
    void deleteAllByUserId(UUID userId);
    boolean existsByUserIdAndTypeAndUsedIsFalseAndExpiresAtAfter(UUID userId, TokenType type, LocalDateTime now);

    // To get records by column that contains a value equal to or similar to the one provided.
    List<Token> findAllByValueContaining(String value);
}
