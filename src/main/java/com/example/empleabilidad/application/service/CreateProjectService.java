package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.ProjectDto;
import com.example.empleabilidad.application.port.in.CreateProjectUseCase;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class CreateProjectService implements CreateProjectUseCase {
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public CreateProjectService(ProjectRepositoryPort projectRepository, CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public ProjectDto create(String name) {
        UUID ownerId = currentUserPort.getCurrentUserId();
        if (currentUserPort.getCurrentUserRole() == UserRole.ADMIN) {
            throw new ForbiddenException("Admins cannot create personal projects");
        }
        Project project = Project.create(UUID.randomUUID(), ownerId, name);
        Project saved = projectRepository.save(project);
        return new ProjectDto(saved.getId(), saved.getName(), saved.getStatus());
    }
}
