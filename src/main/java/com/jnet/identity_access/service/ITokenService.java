package com.jnet.identity_access.service;

import com.jnet.identity_access.dto.request.TokenRequestDTO;
import com.jnet.identity_access.dto.request.TokenUpdateRequestDTO;
import com.jnet.identity_access.dto.response.TokenResponseDTO;
import com.jnet.identity_access.enums.TokenType;

import java.util.List;
import java.util.UUID;

public interface ITokenService {
    TokenResponseDTO createToken(TokenRequestDTO request);
    List<TokenResponseDTO> getTokens();
    TokenResponseDTO getTokenById(UUID id);
    List<TokenResponseDTO> getTokensByValue(String value);
    List<TokenResponseDTO> getTokensByType(TokenType type);
    List<TokenResponseDTO> getTokensByUserId(UUID userId);
    List<TokenResponseDTO> getValidTokensByUserId(UUID userId);
    List<TokenResponseDTO> getTokensByExpired(boolean expired);
    List<TokenResponseDTO> getTokensByRevoked(boolean revoked);
    List<TokenResponseDTO> getTokensByUsed(boolean used);
    TokenResponseDTO updateToken(UUID id, TokenUpdateRequestDTO request);
    void deleteToken(UUID id);
    void deleteTokensByUserId(UUID userId);
}