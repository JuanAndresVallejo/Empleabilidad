package com.example.empleabilidad.infrastructure.audit;

import com.example.empleabilidad.application.port.out.AuditLogPort;
import com.example.empleabilidad.application.port.out.ClockPort;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.infrastructure.persistence.entity.AuditLogEntity;
import com.example.empleabilidad.infrastructure.persistence.repository.AuditLogJpaRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuditLogAdapter implements AuditLogPort {
    private final AuditLogJpaRepository repository;
    private final ClockPort clockPort;
    private final CurrentUserPort currentUserPort;

    public AuditLogAdapter(AuditLogJpaRepository repository, ClockPort clockPort, CurrentUserPort currentUserPort) {
        this.repository = repository;
        this.clockPort = clockPort;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public void register(String action, UUID entityId) {
        AuditLogEntity audit = new AuditLogEntity(UUID.randomUUID(), currentUserPort.getCurrentUserId(), action, entityId, clockPort.now());
        repository.save(audit);
    }
}
