package com.example.empleabilidad.infrastructure.persistence.adapter;

import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.domain.model.Task;
import com.example.empleabilidad.infrastructure.persistence.entity.TaskEntity;
import com.example.empleabilidad.infrastructure.persistence.repository.TaskJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class TaskRepositoryAdapter implements TaskRepositoryPort {
    private final TaskJpaRepository repository;

    public TaskRepositoryAdapter(TaskJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Task save(Task task) {
        TaskEntity saved = repository.save(toEntity(task));
        return toDomain(saved);
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return repository.findByIdAndDeletedFalse(id).map(this::toDomain);
    }

    @Override
    public java.util.List<Task> findByProjectId(UUID projectId) {
        return repository.findByProjectIdAndDeletedFalse(projectId).stream()
                .map(this::toDomain)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public long countNotDeletedByProjectId(UUID projectId) {
        return repository.countByProjectIdAndDeletedFalse(projectId);
    }

    @Override
    public long countCompletedNotDeletedByProjectId(UUID projectId) {
        return repository.countByProjectIdAndCompletedTrueAndDeletedFalse(projectId);
    }

    private TaskEntity toEntity(Task task) {
        return new TaskEntity(
                task.getId(),
                task.getProjectId(),
                task.getTitle(),
                task.isCompleted(),
                task.isDeleted()
        );
    }

    private Task toDomain(TaskEntity entity) {
        return new Task(
                entity.getId(),
                entity.getProjectId(),
                entity.getTitle(),
                entity.isCompleted(),
                entity.isDeleted()
        );
    }
}
