package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.TaskDto;
import com.example.empleabilidad.application.port.in.CompleteTaskUseCase;
import com.example.empleabilidad.application.port.out.AuditLogPort;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.NotificationPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.domain.exception.ConflictException;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.exception.NotFoundException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.Task;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class CompleteTaskService implements CompleteTaskUseCase {
    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final AuditLogPort auditLogPort;
    private final NotificationPort notificationPort;
    private final CurrentUserPort currentUserPort;

    public CompleteTaskService(TaskRepositoryPort taskRepository,
                               ProjectRepositoryPort projectRepository,
                               AuditLogPort auditLogPort,
                               NotificationPort notificationPort,
                               CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.auditLogPort = auditLogPort;
        this.notificationPort = notificationPort;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public TaskDto complete(UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .filter(t -> !t.isDeleted())
                .orElseThrow(() -> new NotFoundException("Task not found"));

        Project project = projectRepository.findById(task.getProjectId())
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new NotFoundException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        UserRole role = currentUserPort.getCurrentUserRole();
        if (role != UserRole.ADMIN && !project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot modify this task");
        }

        if (task.isCompleted()) {
            throw new ConflictException("Task already completed");
        }

        task.complete();
        Task saved = taskRepository.save(task);
        auditLogPort.register("TASK_COMPLETED", saved.getId());
        notificationPort.notify("Task completed: " + saved.getTitle());
        return new TaskDto(saved.getId(), saved.getProjectId(), saved.getTitle(), saved.isCompleted());
    }
}
