package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.ProjectDto;
import com.example.empleabilidad.application.port.in.ActivateProjectUseCase;
import com.example.empleabilidad.application.port.out.AuditLogPort;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.NotificationPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.domain.exception.BadRequestException;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.exception.NotFoundException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class ActivateProjectService implements ActivateProjectUseCase {
    private final ProjectRepositoryPort projectRepository;
    private final TaskRepositoryPort taskRepository;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;
    private final CurrentUserPort currentUserPort;

    public ActivateProjectService(ProjectRepositoryPort projectRepository,
                                  TaskRepositoryPort taskRepository,
                                  AuditLogPort auditLogPort,
                                  NotificationPort notificationPort,
                                  CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public ProjectDto activate(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new NotFoundException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        UserRole role = currentUserPort.getCurrentUserRole();
        if (role != UserRole.ADMIN && !project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot modify this project");
        }

        long tasksCount = taskRepository.countNotDeletedByProjectId(projectId);
        if (tasksCount == 0) {
            throw new BadRequestException("Project must have at least one task to activate");
        }

        project.activate();
        Project saved = projectRepository.save(project);
        auditLogPort.register("PROJECT_ACTIVATED", saved.getId());
        notificationPort.notify("Project activated: " + saved.getName());
        return new ProjectDto(saved.getId(), saved.getName(), saved.getStatus());
    }
}
