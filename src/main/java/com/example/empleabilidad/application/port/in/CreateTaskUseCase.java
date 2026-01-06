package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.TaskDto;

import java.util.UUID;

public interface CreateTaskUseCase {
    TaskDto create(UUID projectId, String title);
}
