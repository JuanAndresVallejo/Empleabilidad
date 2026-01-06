package com.example.empleabilidad.domain.model;

import com.example.empleabilidad.domain.exception.BadRequestException;

import java.util.Objects;
import java.util.UUID;

public class Task {
    private final UUID id;
    private final UUID projectId;
    private String title;
    private boolean completed;
    private boolean deleted;

    public Task(UUID id, UUID projectId, String title, boolean completed, boolean deleted) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.projectId = Objects.requireNonNull(projectId, "projectId is required");
        setTitle(title);
        this.completed = completed;
        this.deleted = deleted;
    }

    public static Task create(UUID id, UUID projectId, String title) {
        return new Task(id, projectId, title, false, false);
    }

    public void complete() {
        this.completed = true;
    }

    public void markDeleted() {
        this.deleted = true;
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

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new BadRequestException("Task title is required");
        }
        this.title = title.trim();
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isDeleted() {
        return deleted;
    }
}
