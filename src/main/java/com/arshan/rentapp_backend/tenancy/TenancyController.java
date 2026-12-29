package com.arshan.rentapp_backend.tenancy;

import com.arshan.rentapp_backend.tenancy.dto.TenancyRequestDto;
import com.arshan.rentapp_backend.tenancy.dto.TenancyResponseDto;
import com.arshan.rentapp_backend.tenant.TenantService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Validated
@RequestMapping("/api/tenancies")
public class TenancyController {

    private final TenancyService tenancyService;

    public TenancyController(TenancyService tenancyService) {
        this.tenancyService = tenancyService;
    }

    @PostMapping
    public ResponseEntity<TenancyResponseDto> createTenancy(
            @Valid @RequestBody TenancyRequestDto tenancyRequestDto){
        TenancyResponseDto response = tenancyService.createTenancy(tenancyRequestDto);
        return ResponseEntity.ok(response);
    }
}
