package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.UserDto;
import com.example.empleabilidad.application.port.in.ListUsersUseCase;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.UserRepositoryPort;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.List;
import java.util.stream.Collectors;

public class ListUsersService implements ListUsersUseCase {
    private final UserRepositoryPort userRepository;
    private final CurrentUserPort currentUserPort;

    public ListUsersService(UserRepositoryPort userRepository, CurrentUserPort currentUserPort) {
        this.userRepository = userRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<UserDto> list() {
        if (currentUserPort.getCurrentUserRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Admin access required");
        }
        return userRepository.findAll().stream()
                .map(user -> new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getRole()))
                .collect(Collectors.toList());
    }
}
