package com.arshan.rentapp_backend.tenancy;

import com.arshan.rentapp_backend.tenancy.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/tenancies")
public class TenancyController {

    private final TenancyService tenancyService;

    public TenancyController(TenancyService tenancyService) {
        this.tenancyService = tenancyService;
    }

    @PostMapping
    public ResponseEntity<TenancyResponseDto> createTenancy(
            @Valid @RequestBody TenancyRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(tenancyService.createTenancy(request));
    }

    @GetMapping
    public ResponseEntity<List<TenancyResponseDto>> getAllTenancies(
            @RequestParam(required = false) TenancyStatus status) {
        return ResponseEntity.ok(tenancyService.getAllTenancies(status));
    }

    @GetMapping("/me")
    public ResponseEntity<List<TenancyResponseDto>> getMyTenancies() {
        return ResponseEntity.ok(tenancyService.getMyTenancies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenancyResponseDto> getTenancyById(@PathVariable Long id) {
        return ResponseEntity.ok(tenancyService.getTenancyById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenancyResponseDto> updateTenancy(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTenancyRequestDto request) {
        return ResponseEntity.ok(tenancyService.updateTenancy(id, request));
    }

    @PostMapping("/{id}/close")
    public ResponseEntity<TenancyResponseDto> closeTenancy(
            @PathVariable Long id,
            @Valid @RequestBody CloseTenancyRequestDto request) {
        return ResponseEntity.ok(tenancyService.closeTenancy(id, request));
    }
}