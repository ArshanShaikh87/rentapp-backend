package com.arshan.rentapp_backend.exception;

public class MethodArgumentNotValidException extends  RuntimeException {
    public MethodArgumentNotValidException(String message) {
        super(message);
    }
}
