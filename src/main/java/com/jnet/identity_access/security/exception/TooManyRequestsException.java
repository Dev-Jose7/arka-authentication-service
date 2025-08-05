package com.jnet.identity_access.security.exception;

public class TooManyRequestsException extends RuntimeException {
    public TooManyRequestsException(){
        super("Too many attempts");
    }

    public TooManyRequestsException(String message) {
        super(message);
    }
}
