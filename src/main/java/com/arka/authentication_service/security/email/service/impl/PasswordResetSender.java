package com.arka.authentication_service.security.email.service.impl;

import com.arka.authentication_service.security.email.service.base.AbstractJavaMailService;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetSender extends AbstractJavaMailService {

    public PasswordResetSender(JavaMailSender mailSender){
        super(mailSender);
    }

    @Override
    public void createMail(String toEmail, String resetUrl) {
        String subject = "Please reset your password";
        String body = "<p>Click the link below to reset your password:</p>" +
                "<a href=\"" + resetUrl + "\">Reset password</a>";

        sendMail(toEmail, subject, body);
    }
}
