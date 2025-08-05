package com.jnet.identity_access.service;

import com.jnet.identity_access.dto.request.TokenRequestDTO;
import com.jnet.identity_access.dto.request.TokenUpdateRequestDTO;
import com.jnet.identity_access.dto.response.TokenResponseDTO;
import com.jnet.identity_access.enums.TokenType;
import com.jnet.identity_access.model.Token;
import com.jnet.identity_access.model.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ITokenService {
    Token createToken(String tokenValue, User user, TokenType type, LocalDateTime expiration);
    List<TokenResponseDTO> getTokens();
    TokenResponseDTO getTokenById(UUID id);
    Token getTokenByValue(String value);
    List<TokenResponseDTO> getTokensByValue(String value);
    List<TokenResponseDTO> getTokensByType(TokenType type);
    List<TokenResponseDTO> getTokensByUserId(UUID userId);
    List<TokenResponseDTO> getValidTokensByUserId(UUID userId);
    List<TokenResponseDTO> getTokensByExpired(boolean expired);
    List<TokenResponseDTO> getTokensByRevoked(boolean revoked);
    List<TokenResponseDTO> getTokensByUsed(boolean used);
    Token updateToken(Token token, boolean expired, boolean revoked,  boolean used);
    void deleteToken(Token token);
    void deleteTokensByUserId(UUID userId);
    boolean existsTokenVerifyEmail(UUID userId);
    boolean existsTokenPasswordReset(UUID id);
}