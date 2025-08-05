package com.arka.authentication_service.security.auth.service;

import com.arka.authentication_service.security.auth.dto.request.EmailRecipientRequestDTO;
import com.arka.authentication_service.security.auth.dto.request.EmailVerificationRequestDTO;
import com.arka.authentication_service.security.auth.dto.response.EmailVerificationResponseDTO;

public interface IPasswordResetService {
    void sendPasswordResetToken(EmailRecipientRequestDTO request);
    EmailVerificationResponseDTO confirmPasswordResetToken(EmailVerificationRequestDTO request);
}
