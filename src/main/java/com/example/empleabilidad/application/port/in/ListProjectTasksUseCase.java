package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.TaskViewDto;

import java.util.List;
import java.util.UUID;

public interface ListProjectTasksUseCase {
    List<TaskViewDto> list(UUID projectId);
}
