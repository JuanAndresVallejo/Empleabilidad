package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.AuditLogDto;
import com.example.empleabilidad.application.port.in.ListAuditUseCase;
import com.example.empleabilidad.application.port.out.AuditLogRepositoryPort;
import com.example.empleabilidad.application.port.out.CurrentUserPort;

import java.util.List;
import java.util.UUID;

public class ListAuditService implements ListAuditUseCase {
    private final AuditLogRepositoryPort auditLogRepository;
    private final CurrentUserPort currentUserPort;

    public ListAuditService(AuditLogRepositoryPort auditLogRepository, CurrentUserPort currentUserPort) {
        this.auditLogRepository = auditLogRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<AuditLogDto> list() {
        UUID userId = currentUserPort.getCurrentUserId();
        return auditLogRepository.findByUserId(userId);
    }
}
