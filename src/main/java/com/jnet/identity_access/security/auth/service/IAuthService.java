package com.jnet.identity_access.security.auth.service;

import com.jnet.identity_access.security.auth.dto.AuthRequestDTO;
import com.jnet.identity_access.security.auth.dto.AuthResponseDTO;

public interface IAuthService {
    AuthResponseDTO authentication(AuthRequestDTO request);
}
