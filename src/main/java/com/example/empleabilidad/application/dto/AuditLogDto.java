package com.example.empleabilidad.application.dto;

import java.time.Instant;
import java.util.UUID;

public class AuditLogDto {
    private final UUID id;
    private final UUID userId;
    private final String action;
    private final UUID entityId;
    private final Instant createdAt;

    public AuditLogDto(UUID id, UUID userId, String action, UUID entityId, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.action = action;
        this.entityId = entityId;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getAction() {
        return action;
    }

    public UUID getEntityId() {
        return entityId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
