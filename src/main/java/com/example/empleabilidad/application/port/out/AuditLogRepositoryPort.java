package com.example.empleabilidad.application.port.out;

import com.example.empleabilidad.application.dto.AuditLogDto;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepositoryPort {
    List<AuditLogDto> findByUserId(UUID userId);
}
