package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.TaskDto;
import com.example.empleabilidad.application.port.in.CreateTaskUseCase;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.exception.NotFoundException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.Task;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class CreateTaskService implements CreateTaskUseCase {
    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public CreateTaskService(TaskRepositoryPort taskRepository,
                             ProjectRepositoryPort projectRepository,
                             CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public TaskDto create(UUID projectId, String title) {
        Project project = projectRepository.findById(projectId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new NotFoundException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        UserRole role = currentUserPort.getCurrentUserRole();
        if (role == UserRole.ADMIN && project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("Admins cannot create tasks for their own projects");
        }
        if (role != UserRole.ADMIN && !project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot modify this project");
        }

        Task task = Task.create(UUID.randomUUID(), projectId, title);
        Task saved = taskRepository.save(task);
        return new TaskDto(saved.getId(), saved.getProjectId(), saved.getTitle(), saved.isCompleted());
    }
}
