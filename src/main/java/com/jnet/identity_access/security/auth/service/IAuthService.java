package com.jnet.identity_access.security.auth.service;

import com.jnet.identity_access.security.auth.dto.AuthRequestDTO;
import com.jnet.identity_access.security.auth.dto.AuthResponseDTO;
import com.jnet.identity_access.security.auth.dto.RefreshRequestDTO;

public interface IAuthService {
    AuthResponseDTO authentication(AuthRequestDTO request);
    AuthResponseDTO refreshToken(RefreshRequestDTO request);
    void logout(RefreshRequestDTO request);
}
