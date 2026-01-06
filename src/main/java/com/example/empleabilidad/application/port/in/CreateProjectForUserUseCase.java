package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.ProjectDto;

import java.util.UUID;

public interface CreateProjectForUserUseCase {
    ProjectDto create(UUID userId, String name);
}
