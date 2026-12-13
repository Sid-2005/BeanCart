package com.beancart.authservice.exception;

public class EmailExists extends RuntimeException{

    public EmailExists(String msg)
    {
        super(msg);
    }
}
