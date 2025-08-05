package com.arka.authentication_service.service.impl;

import com.arka.authentication_service.dto.response.TokenResponseDTO;
import com.arka.authentication_service.dto.response.UserResponseDTO;
import com.arka.authentication_service.enums.TokenType;
import com.arka.authentication_service.exception.ResourceNotFoundException;
import com.arka.authentication_service.model.Token;
import com.arka.authentication_service.model.User;
import com.arka.authentication_service.repository.TokenRepository;
import com.arka.authentication_service.service.ITokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements ITokenService {

    private final TokenRepository tokenRepository;

    @Override
    public Token createToken(String tokenValue, User user, TokenType type, LocalDateTime expiration){
        Token token = new Token();
        token.setValue(tokenValue);
        token.setUser(user);
        token.setType(type);
        token.setExpired(false);
        token.setRevoked(false);
        token.setUsed(false);
        token.setExpiresAt(expiration);

        return tokenRepository.save(token);
    }

    @Override
    public List<TokenResponseDTO> getTokens() {
        return createResponseList(tokenRepository.findAll());
    }

    @Override
    public TokenResponseDTO getTokenById(UUID id) {
        return createResponse(getTokenByIdOrException(id));
    }

    @Override
    public Token getTokenByValue(String value) {
        return tokenRepository.findByValue(value)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found by value: " + value));
    }

    @Override
    public List<TokenResponseDTO> getTokensByValue(String value) {
        return createResponseList(tokenRepository.findAllByValueContaining(value));
    }

    @Override
    public List<TokenResponseDTO> getTokensByType(TokenType type) {
        return createResponseList(tokenRepository.findAllByType(type));
    }

    @Override
    public List<TokenResponseDTO> getTokensByUserId(UUID userId) {
        return createResponseList(tokenRepository.findAllByUserId(userId));
    }

    @Override
    public List<TokenResponseDTO> getValidTokensByUserId(UUID userId) {
        return createResponseList(tokenRepository.findAllByUserIdAndExpiredFalseAndRevokedFalse(userId));
    }

    @Override
    public List<TokenResponseDTO> getTokensByExpired(boolean expired) {
        return createResponseList(tokenRepository.findAllByExpired(expired));
    }

    @Override
    public List<TokenResponseDTO> getTokensByRevoked(boolean revoked) {
        return createResponseList(tokenRepository.findAllByRevoked(revoked));
    }

    @Override
    public List<TokenResponseDTO> getTokensByUsed(boolean used) {
        return createResponseList(tokenRepository.findAllByUsed(used));
    }

    @Override
    public Token updateToken(Token token, boolean expired, boolean revoked,  boolean used){
        token.setExpired(expired);
        token.setRevoked(revoked);
        token.setUsed(used);

        return tokenRepository.save(token);
    }

    @Override
    public void deleteToken(Token token) {
        tokenRepository.delete(token);
    }

    @Override
    public void deleteTokensByUserId(UUID userId) {
        tokenRepository.deleteAllByUserId(userId);
    }

    @Override
    public boolean existsTokenVerifyEmail(UUID userId) {
        return tokenRepository.existsByUserIdAndTypeAndUsedIsFalseAndExpiresAtAfter(
                userId,
                TokenType.VERIFICATION_EMAIL,
                LocalDateTime.now());
    }

    public boolean existsTokenPasswordReset(UUID userId) {
        return tokenRepository.existsByUserIdAndTypeAndUsedIsFalseAndExpiresAtAfter(
                userId,
                TokenType.PASSWORD_RESET,
                LocalDateTime.now()
        );
    }

    // Auxiliary Methods

    private Token getTokenByIdOrException(UUID id) {
        return tokenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found."));
    }

    private TokenResponseDTO createResponse(Token token) {
        return new TokenResponseDTO(
                token.getId(),
                token.getValue(),
                createResponseUser(token.getUser()),
                token.getType(),
                token.isExpired(),
                token.isRevoked(),
                token.isUsed(),
                token.getExpiresAt(),
                token.getCreatedAt(),
                token.getUpdatedAt()
        );
    }

    private UserResponseDTO createResponseUser(User user){
        return new UserResponseDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getLastLogin()
        );
    }

    private List<TokenResponseDTO> createResponseList(List<Token> tokens) {
        return tokens.stream().map(this::createResponse).collect(Collectors.toList());
    }
}