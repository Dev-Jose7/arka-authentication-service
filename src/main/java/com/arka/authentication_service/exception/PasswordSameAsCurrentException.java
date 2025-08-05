package com.arka.authentication_service.exception;

public class PasswordSameAsCurrentException extends RuntimeException {

    public PasswordSameAsCurrentException() {
        super("The new password must be different from the current password.");
    }

    public PasswordSameAsCurrentException(String message) {
        super(message);
    }
}
