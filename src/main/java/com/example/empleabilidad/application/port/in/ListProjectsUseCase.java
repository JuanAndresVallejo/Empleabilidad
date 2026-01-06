package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.ProjectViewDto;

import java.util.List;

public interface ListProjectsUseCase {
    List<ProjectViewDto> list();
}
