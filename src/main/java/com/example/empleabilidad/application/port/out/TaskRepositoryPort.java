package com.example.empleabilidad.application.port.out;

import com.example.empleabilidad.domain.model.Task;

import java.util.Optional;
import java.util.UUID;

public interface TaskRepositoryPort {
    Task save(Task task);

    Optional<Task> findById(UUID id);

    java.util.List<Task> findByProjectId(UUID projectId);

    long countNotDeletedByProjectId(UUID projectId);

    long countCompletedNotDeletedByProjectId(UUID projectId);
}
