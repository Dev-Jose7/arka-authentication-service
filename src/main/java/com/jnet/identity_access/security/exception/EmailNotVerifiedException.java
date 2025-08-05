package com.jnet.identity_access.security.exception;

public class EmailNotVerifiedException extends RuntimeException{

    public EmailNotVerifiedException(){
        super("Email address not verified");
    }

    public EmailNotVerifiedException(String message){
        super(message);
    }
}
