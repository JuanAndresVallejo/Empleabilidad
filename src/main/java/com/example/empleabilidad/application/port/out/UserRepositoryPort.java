package com.example.empleabilidad.application.port.out;

import com.example.empleabilidad.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {
    User save(User user);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    Optional<User> findById(UUID id);

    java.util.List<User> findAll();
}
