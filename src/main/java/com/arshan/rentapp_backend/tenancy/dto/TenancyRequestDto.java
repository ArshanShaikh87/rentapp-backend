package com.arshan.rentapp_backend.tenancy.dto;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Range;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TenancyRequestDto(
        @NotNull
        Long tenantId,
        @NotNull
        Long propertyId,
        @NotNull
        LocalDate startDate,
        @NotNull @Positive
        BigDecimal monthlyRent,
        @NotNull @PositiveOrZero
        BigDecimal securityDeposit,
        @NotNull @Range(min = 1, max = 31)
        Integer rentDueDay,
        @Size(max = 1000)
        String agreementUrl,
        @NotNull @Min(0) @Max(365)
        Integer noticePeriodDays) {
}
