package com.example.empleabilidad.application.port.out;

import com.example.empleabilidad.application.dto.RefreshTokenRecord;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepositoryPort {
    void save(RefreshTokenRecord record);

    Optional<RefreshTokenRecord> findActiveByHash(String tokenHash, Instant now);

    void revoke(UUID id, Instant revokedAt);
}
