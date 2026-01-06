package com.example.empleabilidad.infrastructure.persistence.adapter;

import com.example.empleabilidad.application.dto.RefreshTokenRecord;
import com.example.empleabilidad.application.port.out.RefreshTokenRepositoryPort;
import com.example.empleabilidad.infrastructure.persistence.entity.RefreshTokenEntity;
import com.example.empleabilidad.infrastructure.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepositoryPort {
    private final RefreshTokenJpaRepository repository;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(RefreshTokenRecord record) {
        RefreshTokenEntity entity = new RefreshTokenEntity(
                record.getId(),
                record.getUserId(),
                record.getTokenHash(),
                record.getIssuedAt(),
                record.getExpiresAt(),
                record.getRevokedAt()
        );
        repository.save(entity);
    }

    @Override
    public Optional<RefreshTokenRecord> findActiveByHash(String tokenHash, Instant now) {
        return repository.findByTokenHashAndRevokedAtIsNullAndExpiresAtAfter(tokenHash, now)
                .map(this::toRecord);
    }

    @Override
    public void revoke(UUID id, Instant revokedAt) {
        repository.findById(id).ifPresent(entity -> {
            RefreshTokenEntity updated = new RefreshTokenEntity(
                    entity.getId(),
                    entity.getUserId(),
                    entity.getTokenHash(),
                    entity.getIssuedAt(),
                    entity.getExpiresAt(),
                    revokedAt
            );
            repository.save(updated);
        });
    }

    private RefreshTokenRecord toRecord(RefreshTokenEntity entity) {
        return new RefreshTokenRecord(
                entity.getId(),
                entity.getUserId(),
                entity.getTokenHash(),
                entity.getIssuedAt(),
                entity.getExpiresAt(),
                entity.getRevokedAt()
        );
    }
}
