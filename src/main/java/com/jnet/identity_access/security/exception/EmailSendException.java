package com.jnet.identity_access.security.exception;

public class EmailSendException extends RuntimeException{

    public EmailSendException(){
        super("Failed to send email");
    }

    public EmailSendException(String message){
        super(message);
    }
}
