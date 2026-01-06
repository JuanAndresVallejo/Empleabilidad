package com.example.empleabilidad.application.port.in;

import com.example.empleabilidad.application.dto.AuditLogDto;

import java.util.List;

public interface ListAuditUseCase {
    List<AuditLogDto> list();
}
