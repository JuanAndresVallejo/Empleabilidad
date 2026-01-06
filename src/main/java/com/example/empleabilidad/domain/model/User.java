package com.example.empleabilidad.domain.model;

import java.util.Objects;
import java.util.UUID;

public class User {
    private final UUID id;
    private final String username;
    private final String email;
    private final String password;
    private final UserRole role;

    public User(UUID id, String username, String email, String password, UserRole role) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.username = Objects.requireNonNull(username, "username is required");
        this.email = Objects.requireNonNull(email, "email is required");
        this.password = Objects.requireNonNull(password, "password is required");
        this.role = Objects.requireNonNull(role, "role is required");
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

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }
}
