package com.example.empleabilidad.infrastructure.audit;

import com.example.empleabilidad.application.dto.AuditLogDto;
import com.example.empleabilidad.application.port.out.AuditLogRepositoryPort;
import com.example.empleabilidad.infrastructure.persistence.repository.AuditLogJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class AuditLogReadAdapter implements AuditLogRepositoryPort {
    private final AuditLogJpaRepository repository;

    public AuditLogReadAdapter(AuditLogJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AuditLogDto> findByUserId(UUID userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(entity -> new AuditLogDto(
                        entity.getId(),
                        entity.getUserId(),
                        entity.getAction(),
                        entity.getEntityId(),
                        entity.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
}
