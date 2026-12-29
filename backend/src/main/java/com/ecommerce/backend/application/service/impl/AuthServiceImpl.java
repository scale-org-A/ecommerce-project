package com.ecommerce.backend.application.service.impl;

import com.ecommerce.backend.application.dto.request.LoginRequest;
import com.ecommerce.backend.application.dto.request.RegisterRequest;
import com.ecommerce.backend.application.dto.response.AuthResponse;
import com.ecommerce.backend.application.exception.BadRequestException;
import com.ecommerce.backend.application.service.ActivityLogService;
import com.ecommerce.backend.application.service.AuthService;
import com.ecommerce.backend.application.service.RefreshTokenService;
import com.ecommerce.backend.domain.entity.RefreshToken;
import com.ecommerce.backend.domain.entity.User;
import com.ecommerce.backend.domain.enums.Role;
import com.ecommerce.backend.infrastructure.repository.UserRepository;
import com.ecommerce.backend.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final ActivityLogService activityLogService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Bu email zaten kayıtlı");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.INDIVIDUAL);
        user.setGender(request.getGender());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());

        userRepository.save(user);
        activityLogService.log("REGISTER", user.getEmail(), "INDIVIDUAL", "Yeni kullanıcı kaydoldu");

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getEmail());
        return new AuthResponse(token, refreshToken.getToken(), user.getEmail(), user.getRole().name(), user.getFirstName(), user.getLastName());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        activityLogService.log("LOGIN", user.getEmail(), user.getRole().name(), "Kullanıcı giriş yaptı");

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getEmail());
        return new AuthResponse(token, refreshToken.getToken(), user.getEmail(), user.getRole().name(), user.getFirstName(), user.getLastName());
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(String refreshToken) {
        RefreshToken token = refreshTokenService.findByToken(refreshToken);
        refreshTokenService.verifyExpiration(token);
        User user = token.getUser();
        String newAccessToken = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(newAccessToken, token.getToken(), user.getEmail(), user.getRole().name(), user.getFirstName(), user.getLastName());
    }
}

