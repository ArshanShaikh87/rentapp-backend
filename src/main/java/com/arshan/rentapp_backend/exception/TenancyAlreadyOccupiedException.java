package com.arshan.rentapp_backend.exception;

public class TenancyAlreadyOccupiedException extends RuntimeException {
    public TenancyAlreadyOccupiedException(String message) {
        super(message);
    }
}
