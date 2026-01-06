package com.example.empleabilidad.infrastructure.persistence.adapter;

import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.ProjectStatus;
import com.example.empleabilidad.infrastructure.persistence.entity.ProjectEntity;
import com.example.empleabilidad.infrastructure.persistence.entity.ProjectStatusEntity;
import com.example.empleabilidad.infrastructure.persistence.repository.ProjectJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {
    private final ProjectJpaRepository repository;

    public ProjectRepositoryAdapter(ProjectJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Project save(Project project) {
        ProjectEntity saved = repository.save(toEntity(project));
        return toDomain(saved);
    }

    @Override
    public Optional<Project> findById(UUID id) {
        return repository.findByIdAndDeletedFalse(id).map(this::toDomain);
    }

    @Override
    public List<Project> findByOwnerId(UUID ownerId) {
        return repository.findByOwnerIdAndDeletedFalse(ownerId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Project> findAllNotDeleted() {
        return repository.findByDeletedFalse().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private ProjectEntity toEntity(Project project) {
        return new ProjectEntity(
                project.getId(),
                project.getOwnerId(),
                project.getName(),
                ProjectStatusEntity.valueOf(project.getStatus().name()),
                project.isDeleted()
        );
    }

    private Project toDomain(ProjectEntity entity) {
        return new Project(
                entity.getId(),
                entity.getOwnerId(),
                entity.getName(),
                ProjectStatus.valueOf(entity.getStatus().name()),
                entity.isDeleted()
        );
    }
}
