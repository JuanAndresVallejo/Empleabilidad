package com.example.empleabilidad.infrastructure.persistence.repository;

import com.example.empleabilidad.infrastructure.persistence.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {
    Optional<TaskEntity> findByIdAndDeletedFalse(UUID id);

    List<TaskEntity> findByProjectIdAndDeletedFalse(UUID projectId);

    long countByProjectIdAndDeletedFalse(UUID projectId);

    long countByProjectIdAndCompletedTrueAndDeletedFalse(UUID projectId);
}
