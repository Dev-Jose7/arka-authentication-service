package com.jnet.identity_access.service.impl;

import com.jnet.identity_access.dto.request.TokenRequestDTO;
import com.jnet.identity_access.dto.request.TokenUpdateRequestDTO;
import com.jnet.identity_access.dto.response.TokenResponseDTO;
import com.jnet.identity_access.dto.response.UserResponseDTO;
import com.jnet.identity_access.enums.TokenType;
import com.jnet.identity_access.exception.ResourceAlreadyExistsException;
import com.jnet.identity_access.exception.ResourceNotFoundException;
import com.jnet.identity_access.model.Token;
import com.jnet.identity_access.model.User;
import com.jnet.identity_access.repository.TokenRepository;
import com.jnet.identity_access.repository.UserRepository;
import com.jnet.identity_access.service.ITokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TokenServiceImpl implements ITokenService {

    private final TokenRepository tokenRepository;
    private final UserRepository userRepository;

    @Override
    public TokenResponseDTO createToken(TokenRequestDTO request) {
        Token token = tokenRepository.save(createEntity(request));
        return createResponse(token);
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
    public TokenResponseDTO updateToken(UUID id, TokenUpdateRequestDTO request) {
        Token token = tokenRepository.save(updateEntity(id, request));
        return createResponse(token);
    }

    @Override
    public void deleteToken(UUID id) {
        Token token = getTokenByIdOrException(id);
        tokenRepository.delete(token);
    }

    @Override
    public void deleteTokensByUserId(UUID userId) {
        tokenRepository.deleteAllByUserId(userId);
    }

    // Auxiliary Methods

    private Token getTokenByIdOrException(UUID id) {
        return tokenRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found."));
    }

    private User getUserByIdOrException(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private void validateUniqueToken(String value, UUID id) {
        boolean exists = id == null
                ? tokenRepository.existsByValue(value)
                : tokenRepository.existsByValueAndIdNot(value, id);

        if (exists) throw new ResourceAlreadyExistsException("Token already exists.");
    }

    private Token createEntity(TokenRequestDTO request) {
        validateUniqueToken(request.getValue(), null);

        Token newToken = new Token();
        newToken.setValue(request.getValue());
        newToken.setUser(getUserByIdOrException(request.getUserId()));
        newToken.setType(request.getType());
        newToken.setExpired(false);
        newToken.setRevoked(false);
        newToken.setUsed(false);
        newToken.setExpiresAt(request.getExpiresAt());
        return newToken;
    }

    private Token updateEntity(UUID id, TokenUpdateRequestDTO request) {
        Token oldToken = getTokenByIdOrException(id);

        if (request.getValue() != null) validateUniqueToken(request.getValue(), id);

        Token updatedToken = new Token();
        updatedToken.setId(oldToken.getId());
        updatedToken.setUser(oldToken.getUser());
        updatedToken.setType(request.getType() == null ? oldToken.getType() : request.getType());
        updatedToken.setValue(request.getValue() == null ? oldToken.getValue() : request.getValue());
        updatedToken.setExpired(request.getExpired() == null ? oldToken.isExpired() : request.getExpired());
        updatedToken.setRevoked(request.getRevoked() == null ? oldToken.isRevoked() : request.getRevoked());
        updatedToken.setUsed(request.getUsed() == null ? oldToken.isUsed() : request.getUsed());
        updatedToken.setExpiresAt(request.getExpiresAt() == null ? oldToken.getExpiresAt() : request.getExpiresAt());
        return updatedToken;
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