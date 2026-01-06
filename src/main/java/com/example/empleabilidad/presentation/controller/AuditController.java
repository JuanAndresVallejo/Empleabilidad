package com.example.empleabilidad.presentation.controller;

import com.example.empleabilidad.application.dto.AuditLogDto;
import com.example.empleabilidad.application.port.in.ListAuditUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
    private final ListAuditUseCase listAuditUseCase;

    public AuditController(ListAuditUseCase listAuditUseCase) {
        this.listAuditUseCase = listAuditUseCase;
    }

    @GetMapping
    public List<AuditLogDto> list() {
        return listAuditUseCase.list();
    }
}
