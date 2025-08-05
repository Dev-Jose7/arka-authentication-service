package com.arka.authentication_service.security.exception;

public class TooManyRequestsException extends RuntimeException {
    public TooManyRequestsException(){
        super("Too many attempts");
    }

    public TooManyRequestsException(String message) {
        super(message);
    }
}
