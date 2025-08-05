package com.jnet.identity_access.security.auth.service;

import com.jnet.identity_access.security.auth.dto.request.EmailRecipientRequestDTO;
import com.jnet.identity_access.security.auth.dto.request.EmailVerificationRequestDTO;
import com.jnet.identity_access.security.auth.dto.response.EmailVerificationResponseDTO;

public interface IPasswordResetService {
    void sendPasswordResetToken(EmailRecipientRequestDTO request);
    EmailVerificationResponseDTO confirmPasswordResetToken(EmailVerificationRequestDTO request);
}
