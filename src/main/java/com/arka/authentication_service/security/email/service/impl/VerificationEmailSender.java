package com.arka.authentication_service.security.email.service.impl;

import com.arka.authentication_service.security.email.service.base.AbstractJavaMailService;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class VerificationEmailSender extends AbstractJavaMailService {

    public VerificationEmailSender(JavaMailSender mailSender) {
        super(mailSender);
    }

    @Override
    public void createMail(String toEmail, String verificationUrl) {
        String subject = "Please verify your email address";
        String body = "<p>Click the link below to verify your email address:</p>" +
                "<a href=\"" + verificationUrl + "\">Verify Email</a>";

        sendMail(toEmail, subject, body);
    }
}
