package com.example.empleabilidad.application.port.out;

import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public interface CurrentUserPort {
    UUID getCurrentUserId();

    UserRole getCurrentUserRole();
}
