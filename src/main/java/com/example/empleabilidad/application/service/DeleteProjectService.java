package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.port.in.DeleteProjectUseCase;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.exception.NotFoundException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class DeleteProjectService implements DeleteProjectUseCase {
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public DeleteProjectService(ProjectRepositoryPort projectRepository, CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public void delete(UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        UserRole role = currentUserPort.getCurrentUserRole();
        if (role != UserRole.ADMIN && !project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot delete this project");
        }

        project.markDeleted();
        projectRepository.save(project);
    }
}
