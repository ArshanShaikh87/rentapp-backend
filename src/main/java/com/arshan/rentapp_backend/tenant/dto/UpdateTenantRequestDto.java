package com.arshan.rentapp_backend.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateTenantRequestDto(

        @NotBlank
        String fullName,

        @NotBlank
        @Pattern(
                regexp = "^\\+[1-9][0-9]{7,14}$",
                message = "Enter a valid phone number with country code"
        )
        String phoneNo,

        String emergencyContactName,

        String emergencyContactRelationship,

        @Pattern(
                regexp = "^\\+[1-9][0-9]{7,14}$",
                message = "Enter a valid phone number with country code"
        )
        String emergencyContactPhone
) {}