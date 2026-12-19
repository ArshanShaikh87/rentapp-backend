package com.arshan.rentapp_backend.tenant.dto;

public record ResetTenantPasswordResponseDto(
        Long tenantId,
        String loginId,
        String temporaryPassword,
        String message
) {}
