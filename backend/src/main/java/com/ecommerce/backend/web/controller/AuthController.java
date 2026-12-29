package com.ecommerce.backend.web.controller;

import com.ecommerce.backend.application.dto.request.LoginRequest;
import com.ecommerce.backend.application.dto.request.RegisterRequest;
import com.ecommerce.backend.application.dto.response.AuthResponse;
import com.ecommerce.backend.application.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Individual", description = "Herkese açık ve Individual endpointler")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Yeni kullanıcı kaydı", description = "Email, şifre ve rol ile kayıt olur")
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @Operation(summary = "Kullanıcı girişi", description = "Email ve şifre ile giriş yapar, JWT token döner")
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Token yenile", description = "Refresh token ile yeni access token al")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestParam String refreshToken) {
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }
}
