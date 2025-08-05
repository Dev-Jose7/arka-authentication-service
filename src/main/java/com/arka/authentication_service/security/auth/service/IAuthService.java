package com.arka.authentication_service.security.auth.service;

import com.arka.authentication_service.security.auth.dto.request.AuthRequestDTO;
import com.arka.authentication_service.security.auth.dto.response.AuthResponseDTO;
import com.arka.authentication_service.security.auth.dto.request.RefreshRequestDTO;

public interface IAuthService {
    AuthResponseDTO authentication(AuthRequestDTO request);
    AuthResponseDTO refreshToken(RefreshRequestDTO request);
    void logout(RefreshRequestDTO request);
}
