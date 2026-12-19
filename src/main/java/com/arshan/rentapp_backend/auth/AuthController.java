package com.arshan.rentapp_backend.auth;

import com.arshan.rentapp_backend.auth.dto.ChangePasswordRequestDto;
import com.arshan.rentapp_backend.auth.dto.LoginRequest;
import com.arshan.rentapp_backend.auth.dto.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response){
        return authService.login(loginRequest, request, response);
    }

    @GetMapping("/me")
    public LoginResponse getCurrentUser() {
        return authService.getCurrentUser();
    }

    @GetMapping("/csrf")
    public CsrfToken csrfToken(CsrfToken csrfToken){
        return csrfToken;
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changeTenantPassword(
            @Valid @RequestBody ChangePasswordRequestDto request,
            HttpServletRequest httpRequest) {

        authService.changeTenantPassword(request);

        var session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        return ResponseEntity.noContent().build();
    }
}
