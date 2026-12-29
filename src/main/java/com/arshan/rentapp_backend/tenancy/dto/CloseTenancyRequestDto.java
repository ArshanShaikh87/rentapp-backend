package com.arshan.rentapp_backend.tenancy.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record CloseTenancyRequestDto(
        @NotNull(message = "End date is required")
        LocalDate endDate,
        @NotBlank(message = "Reason is required") @Size(max = 500)
        String reason
) {
}