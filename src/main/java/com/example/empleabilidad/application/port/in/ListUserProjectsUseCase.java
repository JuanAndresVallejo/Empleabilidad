package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.ProjectViewDto;

import java.util.List;
import java.util.UUID;

public interface ListUserProjectsUseCase {
    List<ProjectViewDto> list(UUID userId);
}
