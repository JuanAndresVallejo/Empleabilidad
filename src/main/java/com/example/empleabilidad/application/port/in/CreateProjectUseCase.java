package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.ProjectDto;

public interface CreateProjectUseCase {
    ProjectDto create(String name);
}
