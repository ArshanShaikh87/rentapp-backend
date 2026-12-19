package com.arshan.rentapp_backend.tenant.dto;

public record CreateTenantResponseDto(
        Long tenantId,
        String fullName,
        String loginId,
        String temporaryPassword,
        String message
) {
}
