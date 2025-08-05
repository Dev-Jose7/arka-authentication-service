package com.jnet.identity_access.security.exception;

public class EmailAlreadySentException extends RuntimeException {
    public EmailAlreadySentException(){super("A verification email has already been sent.");}
    public EmailAlreadySentException(String message) {
        super(message);
    }
}
