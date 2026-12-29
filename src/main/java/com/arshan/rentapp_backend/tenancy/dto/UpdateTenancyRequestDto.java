package com.arshan.rentapp_backend.tenancy.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdateTenancyRequestDto(
        @NotNull @Positive @Digits(integer = 10, fraction = 2)
        BigDecimal monthlyRent,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2)
        BigDecimal securityDeposit,
        @NotNull @Min(1) @Max(31)
        Integer rentDueDay,
        @Size(max = 1000)
        String agreementUrl,
        @NotNull @Min(0) @Max(365)
        Integer noticePeriodDays
) {
}