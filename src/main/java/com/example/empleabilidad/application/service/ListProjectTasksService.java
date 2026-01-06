package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.TaskViewDto;
import com.example.empleabilidad.application.port.in.ListProjectTasksUseCase;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.exception.NotFoundException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ListProjectTasksService implements ListProjectTasksUseCase {
    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public ListProjectTasksService(TaskRepositoryPort taskRepository,
                                   ProjectRepositoryPort projectRepository,
                                   CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<TaskViewDto> list(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        UserRole role = currentUserPort.getCurrentUserRole();
        if (role != UserRole.ADMIN && !project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot view tasks for this project");
        }

        return taskRepository.findByProjectId(projectId).stream()
                .map(task -> new TaskViewDto(task.getId(), task.getProjectId(), task.getTitle(), task.isCompleted()))
                .collect(Collectors.toList());
    }
}
