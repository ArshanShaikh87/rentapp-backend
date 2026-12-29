package com.arshan.rentapp_backend.tenancy;

import com.arshan.rentapp_backend.tenancy.dto.TenancyResponseDto;

import org.springframework.stereotype.Component;

@Component
public class TenancyMapper {

    public TenancyResponseDto mapToResponse(Tenancy tenancy) {
        return new TenancyResponseDto(
                tenancy.getId(),
                tenancy.getTenant().getId(),
                tenancy.getTenant().getFullName(),
                tenancy.getProperty().getId(),
                tenancy.getProperty().getPropertyNumber(),
                tenancy.getProperty().getSociety().getName(),
                tenancy.getStartDate(),
                tenancy.getEndDate(),
                tenancy.getEndReason(),
                tenancy.getMonthlyRent(),
                tenancy.getSecurityDeposit(),
                tenancy.getRentDueDay(),
                tenancy.getStatus(),
                tenancy.getAgreementUrl(),
                tenancy.getNoticePeriodDays(),
                tenancy.getCreatedAt()
        );
    }

}
