package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.ProjectViewDto;
import com.example.empleabilidad.application.port.in.ListUserProjectsUseCase;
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

public class ListUserProjectsService implements ListUserProjectsUseCase {
    private final ProjectRepositoryPort projectRepository;
    private final TaskRepositoryPort taskRepository;
    private final CurrentUserPort currentUserPort;

    public ListUserProjectsService(ProjectRepositoryPort projectRepository,
                                   TaskRepositoryPort taskRepository,
                                   CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public List<ProjectViewDto> list(UUID userId) {
        if (currentUserPort.getCurrentUserRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Admin access required");
        }

        List<Project> projects = projectRepository.findByOwnerId(userId);
        return projects.stream()
                .map(project -> new ProjectViewDto(
                        project.getId(),
                        project.getName(),
                        project.getStatus(),
                        progressStatus(project.getId())
                ))
                .collect(Collectors.toList());
    }

    private String progressStatus(UUID projectId) {
        long total = taskRepository.countNotDeletedByProjectId(projectId);
        if (total == 0) {
            return "Undone";
        }
        long completed = taskRepository.countCompletedNotDeletedByProjectId(projectId);
        if (completed == 0) {
            return "Undone";
        }
        if (completed == total) {
            return "Done";
        }
        return "In Progress";
    }
}
