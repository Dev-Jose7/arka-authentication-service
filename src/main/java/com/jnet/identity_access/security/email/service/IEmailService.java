package com.jnet.identity_access.security.email.service;

public interface IEmailService {
    void createMail(String toEmail, String verificationUrl);
    void sendMail(String toEmail, String subject, String body);
}
