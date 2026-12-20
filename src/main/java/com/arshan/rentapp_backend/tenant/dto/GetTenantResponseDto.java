package com.arshan.rentapp_backend.tenant.dto;

public record GetTenantResponseDto(
        Long tenantId,
        String fullName,
        String email,
        String phoneNo,
        Boolean isActive,
        String emergencyContactName,
        String emergencyContactRelationship,
        String emergencyContactPhone
) {}