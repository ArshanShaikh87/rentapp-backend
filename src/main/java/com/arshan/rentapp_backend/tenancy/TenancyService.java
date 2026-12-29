package com.arshan.rentapp_backend.tenancy;
import com.arshan.rentapp_backend.exception.ConflictException;
import com.arshan.rentapp_backend.exception.ResourceNotFoundException;
import com.arshan.rentapp_backend.exception.TenancyAlreadyOccupiedException;
import com.arshan.rentapp_backend.exception.TenantAlreadyHasActiveTenancyException;
import com.arshan.rentapp_backend.property.Property;
import com.arshan.rentapp_backend.property.PropertyRepository;
import com.arshan.rentapp_backend.security.CurrentUserService;
import com.arshan.rentapp_backend.tenancy.dto.CloseTenancyRequestDto;
import com.arshan.rentapp_backend.tenancy.dto.TenancyRequestDto;
import com.arshan.rentapp_backend.tenancy.dto.TenancyResponseDto;
import com.arshan.rentapp_backend.tenancy.dto.UpdateTenancyRequestDto;
import com.arshan.rentapp_backend.tenant.TenantDetails;
import com.arshan.rentapp_backend.tenant.TenantRepository;
import com.arshan.rentapp_backend.user.RentAppUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;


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
            throw new ConflictException("Tenant is inactive");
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

        if (tenancyRequestDto.startDate().isAfter(today())) {
            throw new IllegalArgumentException("Start date cannot be in the future.");
        }
        if (tenancyRepository.existsByProperty_IdAndEndDateAfter(property.getId(), tenancyRequestDto.startDate())
                || tenancyRepository.existsByTenant_IdAndEndDateAfter(tenant.getId(), tenancyRequestDto.startDate())) {
            throw new ConflictException("Start date overlaps with a previous tenancy.");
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

    @Transactional(readOnly = true)
    public List<TenancyResponseDto> getAllTenancies(TenancyStatus status) {
        Long ownerId = currentUserService.getCurrentOwner().getId();
        List<Tenancy> tenancies = status == null
                ? tenancyRepository.findAllByOwner_IdOrderByStartDateDesc(ownerId)
                : tenancyRepository.findAllByOwner_IdAndStatusOrderByStartDateDesc(ownerId, status);
        return tenancies.stream().map(tenancyMapper::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public TenancyResponseDto getTenancyById(Long id) {
        return tenancyMapper.mapToResponse(findOwnedTenancy(id));
    }

    @Transactional
    public TenancyResponseDto updateTenancy(Long id, UpdateTenancyRequestDto request) {
        Tenancy tenancy = findOwnedTenancy(id);
        requireActive(tenancy);

        tenancy.setMonthlyRent(request.monthlyRent());
        tenancy.setSecurityDeposit(request.securityDeposit());
        tenancy.setRentDueDay(request.rentDueDay());
        tenancy.setAgreementUrl(request.agreementUrl());
        tenancy.setNoticePeriodDays(request.noticePeriodDays());

        return tenancyMapper.mapToResponse(tenancy);
    }

    @Transactional
    public TenancyResponseDto closeTenancy(Long id, CloseTenancyRequestDto request) {
        Tenancy tenancy = findOwnedTenancy(id);
        requireActive(tenancy);

        if (request.endDate().isBefore(tenancy.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before the start date.");
        }
        if (request.endDate().isAfter(today())) {
            throw new IllegalArgumentException("End date cannot be in the future.");
        }

        tenancy.setEndDate(request.endDate());
        tenancy.setEndReason(request.reason().trim());
        tenancy.setStatus(TenancyStatus.ENDED);

        return tenancyMapper.mapToResponse(tenancy);
    }

    @Transactional(readOnly = true)
    public List<TenancyResponseDto> getMyTenancies() {
        Long userId = currentUserService.getCurrentTenant().getId();
        return tenancyRepository.findAllByTenant_User_IdOrderByStartDateDesc(userId)
                .stream()
                .map(tenancyMapper::mapToResponse)
                .toList();
    }

    private Tenancy findOwnedTenancy(Long id) {
        Long ownerId = currentUserService.getCurrentOwner().getId();
        return tenancyRepository.findByIdAndOwner_Id(id, ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tenancy not found"));
    }

    private void requireActive(Tenancy tenancy) {
        if (tenancy.getStatus() != TenancyStatus.ACTIVE) {
            throw new ConflictException("This tenancy has already ended.");
        }
    }

    private LocalDate today() {
        return LocalDate.now(ZoneId.of("Asia/Kolkata"));
    }
}