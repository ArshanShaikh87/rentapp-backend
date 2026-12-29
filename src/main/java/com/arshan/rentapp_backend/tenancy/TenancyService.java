package com.arshan.rentapp_backend.tenancy;
import com.arshan.rentapp_backend.exception.ResourceNotFoundException;
import com.arshan.rentapp_backend.exception.TenancyAlreadyOccupiedException;
import com.arshan.rentapp_backend.exception.TenantAlreadyHasActiveTenancyException;
import com.arshan.rentapp_backend.property.Property;
import com.arshan.rentapp_backend.property.PropertyRepository;
import com.arshan.rentapp_backend.security.CurrentUserService;
import com.arshan.rentapp_backend.tenancy.dto.TenancyRequestDto;
import com.arshan.rentapp_backend.tenancy.dto.TenancyResponseDto;
import com.arshan.rentapp_backend.tenant.TenantDetails;
import com.arshan.rentapp_backend.tenant.TenantRepository;
import com.arshan.rentapp_backend.user.RentAppUser;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;



@Service
public class TenancyService {
    private final TenantRepository tenantRepository;
    private final TenancyRepository tenancyRepository;
    private final PropertyRepository propertyRepository;
    private final CurrentUserService currentUserService;
    private final TenancyMapper tenancyMapper;
    public TenancyService(
            TenantRepository tenantRepository,
            PropertyRepository propertyRepository,
            TenancyRepository tenancyRepository,
            CurrentUserService currentUserService,
            TenancyMapper tenancyMapper) {
        this.tenantRepository = tenantRepository;
        this.tenancyRepository = tenancyRepository;
        this.propertyRepository = propertyRepository;
        this.currentUserService = currentUserService;
        this.tenancyMapper = tenancyMapper;
    }

    @Transactional
    public TenancyResponseDto createTenancy(TenancyRequestDto tenancyRequestDto) {
        RentAppUser owner = currentUserService.getCurrentOwner();
       TenantDetails tenant = (tenantRepository.findByIdAndOwner_Id(
               tenancyRequestDto.tenantId(), owner.getId()).orElseThrow(() -> new ResourceNotFoundException("Tenant Not Found")));
        if (!Boolean.TRUE.equals(tenant.getUser().getIsActive())) {
            throw new ResourceNotFoundException("Tenant is inactive");
        }
        Property property = propertyRepository.findByIdAndSociety_OwnerAndSociety_IsActiveTrueAndIsActiveTrue(
                tenancyRequestDto.propertyId(), owner );
        if(property == null){
            throw new ResourceNotFoundException("Property Not Found");
        }

        boolean tenancyFound = tenancyRepository.existsByProperty_IdAndStatus(
                property.getId(), TenancyStatus.ACTIVE);
        if(tenancyFound){
            throw new TenancyAlreadyOccupiedException("Property is already occupied an active tenancy is currently ongoing");
        }
        boolean tenantHasTenancy = tenancyRepository.existsByTenant_IdAndStatus(tenant.getId(), TenancyStatus.ACTIVE);
        if(tenantHasTenancy){
            throw new TenantAlreadyHasActiveTenancyException("Cannot assign a new tenancy because this tenant already has an active one.");
        }

        Tenancy tenancy = new Tenancy();
            tenancy.setOwner(owner);
            tenancy.setTenant(tenant);
            tenancy.setProperty(property);
            tenancy.setStartDate(tenancyRequestDto.startDate());
            tenancy.setEndDate(null);
            tenancy.setMonthlyRent(tenancyRequestDto.monthlyRent());
            tenancy.setSecurityDeposit(tenancyRequestDto.securityDeposit());
            tenancy.setRentDueDay(tenancyRequestDto.rentDueDay());
            tenancy.setStatus(TenancyStatus.ACTIVE);
            tenancy.setAgreementUrl(tenancyRequestDto.agreementUrl());
            tenancy.setNoticePeriodDays(tenancyRequestDto.noticePeriodDays());
            Tenancy saveTenancy = tenancyRepository.save(tenancy);

            return tenancyMapper.mapToResponse(saveTenancy);
    }
}