package com.example.empleabilidad.application.dto;

import java.time.Instant;
import java.util.UUID;

public class RefreshTokenPayload {
    private final UUID userId;
    private final Instant issuedAt;
    private final Instant expiresAt;

    public RefreshTokenPayload(UUID userId, Instant issuedAt, Instant expiresAt) {
        this.userId = userId;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
    }

    public UUID getUserId() {
        return userId;
    }

    public Instant getIssuedAt() {
        return issuedAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
