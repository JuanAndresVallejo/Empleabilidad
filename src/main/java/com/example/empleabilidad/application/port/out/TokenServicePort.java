package com.example.empleabilidad.application.port.out;

import com.example.empleabilidad.application.dto.RefreshTokenPayload;
import com.example.empleabilidad.application.dto.TokenPair;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public interface TokenServicePort {
    TokenPair generateTokens(UUID userId, String username, UserRole role);

    RefreshTokenPayload parseRefreshToken(String refreshToken);
}
