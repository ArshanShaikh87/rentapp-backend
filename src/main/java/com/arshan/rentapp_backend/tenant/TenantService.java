package com.arshan.rentapp_backend.tenant;

import com.arshan.rentapp_backend.exception.ConflictException;
import com.arshan.rentapp_backend.exception.EmailAlreadyRegisterException;
import com.arshan.rentapp_backend.exception.TenantNotFoundException;
import com.arshan.rentapp_backend.security.CurrentUserService;
import com.arshan.rentapp_backend.tenancy.TenancyRepository;
import com.arshan.rentapp_backend.tenancy.TenancyStatus;
import com.arshan.rentapp_backend.tenant.dto.*;
import com.arshan.rentapp_backend.user.RentAppUser;
import com.arshan.rentapp_backend.user.UserRepository;
import com.arshan.rentapp_backend.user.UserRole;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;
    private final TenantMapper tenantMapper;
    private final TenancyRepository tenancyRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public TenantService(TenantRepository tenantRepository,
                         UserRepository userRepository,
                         CurrentUserService currentUserService,
                         PasswordEncoder passwordEncoder,
                         TenantMapper tenantMapper,
                         TenancyRepository tenancyRepository) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.passwordEncoder = passwordEncoder;
        this.tenantMapper = tenantMapper;
        this.tenancyRepository = tenancyRepository;
    }

    private String generateTemporaryPassword(){
        int passwordLength = 12;
        StringBuilder password = new StringBuilder(passwordLength);
        String uppercase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowercase = "abcdefghijklmnopqrstuvwxyz";
        String digits = "0123456789";
        String special = "@#$%&*!?";

        password.append(getRandomCharacter(uppercase));
        password.append(getRandomCharacter(lowercase));
        password.append(getRandomCharacter(digits));
        password.append(getRandomCharacter(special));

        String allCharacters = uppercase + lowercase + digits + special;
        for (int i = 4; i < passwordLength; i++) {
            password.append(getRandomCharacter(allCharacters));
        }
        char[] characters = password.toString().toCharArray();
        for (int i = characters.length - 1; i > 0; i--) {
            int randomIndex = secureRandom.nextInt(i + 1);
            char temp = characters[i];
            characters[i] = characters[randomIndex];
            characters[randomIndex] = temp;
        }
        return new String(characters);
}

    private char getRandomCharacter(String characters) {
        int randomIndex = secureRandom.nextInt(characters.length());
        return characters.charAt(randomIndex);
    }

    @Transactional
    public CreateTenantResponseDto createTenant(CreateTenantRequestDto request){

        RentAppUser owner = currentUserService.getCurrentOwner();
        String loginId = request.email().trim().toLowerCase();
        if (userRepository.existsByLoginId(loginId)) {
            throw new EmailAlreadyRegisterException("Tenant email is already registered");
        }
        String temporaryPassword = generateTemporaryPassword();

        RentAppUser tenantUser = new RentAppUser();
        tenantUser.setLoginId(loginId);
        tenantUser.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        tenantUser.setRole(UserRole.TENANT);
        tenantUser.setIsActive(true);
        tenantUser.setMustChangePassword(true);

        RentAppUser savedUser = userRepository.save(tenantUser);

        TenantDetails tenantDetails = tenantMapper.toTenantDetails(
                request,
                savedUser,
                owner
        );

        TenantDetails savedTenant = tenantRepository.save(tenantDetails);

        return tenantMapper.toCreateTenantResponse(
                savedTenant,
                loginId,
                temporaryPassword
        );
    }

    @Transactional(readOnly = true)
    public List<GetTenantResponseDto> getAllTenants() {

        RentAppUser owner = currentUserService.getCurrentOwner();

        List<TenantDetails> tenants =
                tenantRepository.findAllByOwner_Id(owner.getId());

        return tenants.stream()
                .map(tenantMapper::toGetTenantResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GetTenantResponseDto getTenantById(Long tenantId) {

        RentAppUser owner = currentUserService.getCurrentOwner();

        TenantDetails tenant = tenantRepository
                .findByIdAndOwner_Id(tenantId, owner.getId())
                .orElseThrow(() ->
                        new TenantNotFoundException("Tenant not found")
                );

        return tenantMapper.toGetTenantResponse(tenant);
    }

    @Transactional
    public GetTenantResponseDto updateTenant(
            Long tenantId,
            UpdateTenantRequestDto request) {

        RentAppUser owner = currentUserService.getCurrentOwner();

        TenantDetails tenant = tenantRepository
                .findByIdAndOwner_Id(tenantId, owner.getId())
                .orElseThrow(() ->
                        new TenantNotFoundException("Tenant not found")
                );

        tenantMapper.updateTenantDetails(tenant, request);

        return tenantMapper.toGetTenantResponse(tenant);
    }

    @Transactional
    public void deactivateTenant(Long tenantId) {

        RentAppUser owner = currentUserService.getCurrentOwner();

        TenantDetails tenant = tenantRepository
                .findByIdAndOwner_Id(tenantId, owner.getId())
                .orElseThrow(() ->
                        new TenantNotFoundException("Tenant not found")
                );

        RentAppUser tenantUser = tenant.getUser();

        if (tenancyRepository.existsByTenant_IdAndStatus(tenant.getId(), TenancyStatus.ACTIVE)) {
            throw new ConflictException("Close the active tenancy before deactivating this tenant.");
        }

        tenantUser.setIsActive(false);
    }

    @Transactional
    public GetTenantResponseDto updateMyProfile(UpdateTenantRequestDto request) {

        RentAppUser tenantUser = currentUserService.getCurrentTenant();

        TenantDetails tenant = tenantRepository
                .findByUser_Id(tenantUser.getId())
                .orElseThrow(() ->
                        new TenantNotFoundException("Tenant profile not found")
                );

        tenantMapper.updateTenantDetails(tenant, request);

        return tenantMapper.toGetTenantResponse(tenant);
    }

    @Transactional
    public void reactivateTenant(Long tenantId) {

        RentAppUser owner = currentUserService.getCurrentOwner();

        TenantDetails tenant = tenantRepository
                .findByIdAndOwner_Id(tenantId, owner.getId())
                .orElseThrow(() ->
                        new TenantNotFoundException("Tenant not found")
                );

        RentAppUser tenantUser = tenant.getUser();

        tenantUser.setIsActive(true);
    }

    @Transactional
    public ResetTenantPasswordResponseDto resetTenantPassword(Long tenantId) {

        RentAppUser owner = currentUserService.getCurrentOwner();

        TenantDetails tenant = tenantRepository
                .findByIdAndOwner_Id(tenantId, owner.getId())
                .orElseThrow(() ->
                        new TenantNotFoundException("Tenant not found")
                );

        RentAppUser tenantUser = tenant.getUser();

        String temporaryPassword = generateTemporaryPassword();

        tenantUser.setPasswordHash(
                passwordEncoder.encode(temporaryPassword)
        );

        tenantUser.setMustChangePassword(true);

        return new ResetTenantPasswordResponseDto(
                tenant.getId(),
                tenantUser.getLoginId(),
                temporaryPassword,
                "Tenant password reset successfully. Share the temporary password securely."
        );
    }

    @Transactional(readOnly = true)
    public GetTenantResponseDto getMyProfile() {
        RentAppUser tenantUser = currentUserService.getCurrentTenant();
        TenantDetails tenant = tenantRepository
                .findByUser_Id(tenantUser.getId())
                .orElseThrow(() -> new TenantNotFoundException("Tenant profile not found"));
        return tenantMapper.toGetTenantResponse(tenant);
    }
}
