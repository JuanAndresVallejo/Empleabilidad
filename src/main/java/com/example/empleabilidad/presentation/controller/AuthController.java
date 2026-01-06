package com.example.empleabilidad.presentation.controller;

import com.example.empleabilidad.application.dto.TokenPair;
import com.example.empleabilidad.application.port.in.AuthUseCase;
import com.example.empleabilidad.presentation.model.LoginRequest;
import com.example.empleabilidad.presentation.model.LogoutRequest;
import com.example.empleabilidad.presentation.model.RefreshRequest;
import com.example.empleabilidad.presentation.model.RegisterRequest;
import com.example.empleabilidad.presentation.model.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthUseCase authUseCase;

    public AuthController(AuthUseCase authUseCase) {
        this.authUseCase = authUseCase;
    }

    @PostMapping("/register")
    public TokenResponse register(@Valid @RequestBody RegisterRequest request) {
        com.example.empleabilidad.domain.model.UserRole role;
        try {
            role = com.example.empleabilidad.domain.model.UserRole.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new com.example.empleabilidad.domain.exception.BadRequestException("Invalid role");
        }
        TokenPair tokens = authUseCase.register(request.getUsername(), request.getEmail(), request.getPassword(), role);
        return new TokenResponse(tokens.getAccessToken(), tokens.getRefreshToken());
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        TokenPair tokens = authUseCase.login(request.getUsername(), request.getPassword());
        return new TokenResponse(tokens.getAccessToken(), tokens.getRefreshToken());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        TokenPair tokens = authUseCase.refresh(request.getRefreshToken());
        return new TokenResponse(tokens.getAccessToken(), tokens.getRefreshToken());
    }

    @PostMapping("/logout")
    public void logout(@Valid @RequestBody LogoutRequest request) {
        authUseCase.logout(request.getRefreshToken());
    }
}
