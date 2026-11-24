package com.arshan.rentapp_backend.exception;

public class BadCredentialsException extends RuntimeException
{
    public BadCredentialsException(String message)
    {
        super(message);
    }
}
