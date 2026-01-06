package com.example.empleabilidad.presentation.model;

import java.util.UUID;

public class TaskResponse {
    private final UUID id;
    private final UUID projectId;
    private final String title;
    private final boolean completed;

    public TaskResponse(UUID id, UUID projectId, String title, boolean completed) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.completed = completed;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }
}
