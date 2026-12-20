package com.arshan.rentapp_backend.tenant;

import com.arshan.rentapp_backend.tenant.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {
    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }
    @PostMapping
    public ResponseEntity<CreateTenantResponseDto> createTenant(
            @Valid @RequestBody CreateTenantRequestDto createTenantRequestDto) {

        CreateTenantResponseDto createTenantResponseDto = tenantService.createTenant(createTenantRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createTenantResponseDto);
    }

    @GetMapping
    public ResponseEntity<List<GetTenantResponseDto>> getAllTenants() {

        List<GetTenantResponseDto> tenants = tenantService.getAllTenants();

        return ResponseEntity.ok(tenants);
    }

    @GetMapping("/{tenantId}")
    public ResponseEntity<GetTenantResponseDto> getTenantById(
            @PathVariable Long tenantId) {

        GetTenantResponseDto tenant =
                tenantService.getTenantById(tenantId);

        return ResponseEntity.ok(tenant);
    }

    @PutMapping("/{tenantId}")
    public ResponseEntity<GetTenantResponseDto> updateTenant(
            @PathVariable Long tenantId,
            @Valid @RequestBody UpdateTenantRequestDto request) {

        GetTenantResponseDto updatedTenant =
                tenantService.updateTenant(tenantId, request);

        return ResponseEntity.ok(updatedTenant);
    }

    @PatchMapping("/{tenantId}/deactivate")
    public ResponseEntity<Void> deactivateTenant(@PathVariable Long tenantId) {
        tenantService.deactivateTenant(tenantId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me")
    public ResponseEntity<GetTenantResponseDto> updateMyProfile(
            @Valid @RequestBody UpdateTenantRequestDto request) {

        return ResponseEntity.ok(
                tenantService.updateMyProfile(request)
        );
    }

    @PatchMapping("/{tenantId}/reactivate")
    public ResponseEntity<Void> reactivateTenant(@PathVariable Long tenantId) {
        tenantService.reactivateTenant(tenantId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{tenantId}/reset-password")
    public ResponseEntity<ResetTenantPasswordResponseDto> resetTenantPassword(
            @PathVariable Long tenantId) {

        return ResponseEntity.ok(
                tenantService.resetTenantPassword(tenantId)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<GetTenantResponseDto> getMyProfile() {
        return ResponseEntity.ok(tenantService.getMyProfile());
    }
}
