package com.example.empleabilidad.presentation.model;

import com.example.empleabilidad.domain.model.ProjectStatus;

import java.util.UUID;

public class ProjectResponse {
    private final UUID id;
    private final String name;
    private final ProjectStatus status;
    private final String progressStatus;

    public ProjectResponse(UUID id, String name, ProjectStatus status, String progressStatus) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.progressStatus = progressStatus;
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

    public String getProgressStatus() {
        return progressStatus;
    }
}
