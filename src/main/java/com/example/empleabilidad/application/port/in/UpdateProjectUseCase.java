package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.ProjectDto;

import java.util.UUID;

public interface UpdateProjectUseCase {
    ProjectDto rename(UUID projectId, String name);
}
