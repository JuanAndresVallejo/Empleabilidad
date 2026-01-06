package com.example.empleabilidad.domain.model;

import com.example.empleabilidad.domain.exception.BadRequestException;

import java.util.Objects;
import java.util.UUID;

public class Project {
    private final UUID id;
    private final UUID ownerId;
    private String name;
    private ProjectStatus status;
    private boolean deleted;

    public Project(UUID id, UUID ownerId, String name, ProjectStatus status, boolean deleted) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId is required");
        setName(name);
        this.status = Objects.requireNonNull(status, "status is required");
        this.deleted = deleted;
    }

    public static Project create(UUID id, UUID ownerId, String name) {
        return new Project(id, ownerId, name, ProjectStatus.DRAFT, false);
    }

    public void activate() {
        this.status = ProjectStatus.ACTIVE;
    }

    public void markDeleted() {
        this.deleted = true;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException("Project name is required");
        }
        this.name = name.trim();
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public boolean isDeleted() {
        return deleted;
    }
}
