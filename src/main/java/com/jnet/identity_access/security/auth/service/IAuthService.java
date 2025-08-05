package com.jnet.identity_access.security.auth.service;

import com.jnet.identity_access.security.auth.dto.request.AuthRequestDTO;
import com.jnet.identity_access.security.auth.dto.response.AuthResponseDTO;
import com.jnet.identity_access.security.auth.dto.request.RefreshRequestDTO;

public interface IAuthService {
    AuthResponseDTO authentication(AuthRequestDTO request);
    AuthResponseDTO refreshToken(RefreshRequestDTO request);
    void logout(RefreshRequestDTO request);
}
