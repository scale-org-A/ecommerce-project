package com.ecommerce.backend.application.service;

import com.ecommerce.backend.application.dto.request.LoginRequest;
import com.ecommerce.backend.application.dto.request.RegisterRequest;
import com.ecommerce.backend.application.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
}