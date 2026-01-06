package com.example.empleabilidad.infrastructure.persistence.adapter;

import com.example.empleabilidad.application.port.out.UserRepositoryPort;
import com.example.empleabilidad.domain.model.User;
import com.example.empleabilidad.infrastructure.persistence.entity.UserEntity;
import com.example.empleabilidad.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryAdapter implements UserRepositoryPort {
    private final UserJpaRepository repository;

    public UserRepositoryAdapter(UserJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        UserEntity saved = repository.save(toEntity(user));
        return toDomain(saved);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return repository.findByUsername(username).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public java.util.List<User> findAll() {
        return repository.findAll().stream().map(this::toDomain).toList();
    }

    private UserEntity toEntity(User user) {
        return new UserEntity(user.getId(), user.getUsername(), user.getEmail(), user.getPassword(), user.getRole().name());
    }

    private User toDomain(UserEntity entity) {
        String role = entity.getRole();
        com.example.empleabilidad.domain.model.UserRole userRole = role == null
                ? com.example.empleabilidad.domain.model.UserRole.USER
                : com.example.empleabilidad.domain.model.UserRole.valueOf(role);
        return new User(entity.getId(), entity.getUsername(), entity.getEmail(), entity.getPassword(), userRole);
    }
}
