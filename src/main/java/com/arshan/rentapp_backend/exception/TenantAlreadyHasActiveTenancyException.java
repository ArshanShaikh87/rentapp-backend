package com.arshan.rentapp_backend.exception;

public class TenantAlreadyHasActiveTenancyException extends RuntimeException {
    public TenantAlreadyHasActiveTenancyException(String message) {
        super(message);
    }
}
