package com.arshan.rentapp_backend.tenancy.dto;

import com.arshan.rentapp_backend.tenancy.TenancyStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record TenancyResponseDto(
        Long id,
        Long tenantId,
        String tenantName,
        Long propertyId,
        String propertyNumber,
        String societyName,
        LocalDate startDate,
        LocalDate endDate,
        String endReason,
        BigDecimal monthlyRent,
        BigDecimal securityDeposit,
        Integer rentDueDay,
        TenancyStatus status,
        String agreementUrl,
        Integer noticePeriodDays,
        LocalDateTime createdAt
) {
}