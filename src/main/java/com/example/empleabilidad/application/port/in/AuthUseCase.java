package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.TokenPair;
import com.example.empleabilidad.domain.model.UserRole;

public interface AuthUseCase {
    TokenPair register(String username, String email, String password, UserRole role);

    TokenPair login(String username, String password);

    TokenPair refresh(String refreshToken);

    void logout(String refreshToken);
}
