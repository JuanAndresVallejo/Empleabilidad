package com.example.empleabilidad.infrastructure.persistence.repository;

import com.example.empleabilidad.infrastructure.persistence.entity.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectJpaRepository extends JpaRepository<ProjectEntity, UUID> {
    Optional<ProjectEntity> findByIdAndDeletedFalse(UUID id);

    List<ProjectEntity> findByOwnerIdAndDeletedFalse(UUID ownerId);

    List<ProjectEntity> findByDeletedFalse();
}
