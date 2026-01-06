package com.example.empleabilidad.application.dto;

import com.example.empleabilidad.domain.model.ProjectStatus;

import java.util.UUID;

public class ProjectDto {
    private final UUID id;
    private final String name;
    private final ProjectStatus status;

    public ProjectDto(UUID id, String name, ProjectStatus status) {
        this.id = id;
        this.name = name;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public ProjectStatus getStatus() {
        return status;
    }
}
