package com.jnet.identity_access.security.exception;

public class EmailAlreadyVerifiedException extends RuntimeException {

    public EmailAlreadyVerifiedException() {
        super("Email address has already been validated.");
    }

    public EmailAlreadyVerifiedException(String message) {
        super(message);
    }
}
