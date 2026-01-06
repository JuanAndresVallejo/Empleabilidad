package com.example.empleabilidad.application.dto;

import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class UserDto {
    private final UUID id;
    private final String username;
    private final String email;
    private final UserRole role;

    public UserDto(UUID id, String username, String email, UserRole role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }
}
