package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.ProjectDto;
import com.example.empleabilidad.application.port.in.CreateProjectForUserUseCase;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.UserRepositoryPort;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.exception.NotFoundException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class CreateProjectForUserService implements CreateProjectForUserUseCase {
    private final ProjectRepositoryPort projectRepository;
    private final UserRepositoryPort userRepository;
    private final CurrentUserPort currentUserPort;

    public CreateProjectForUserService(ProjectRepositoryPort projectRepository,
                                       UserRepositoryPort userRepository,
                                       CurrentUserPort currentUserPort) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public ProjectDto create(UUID userId, String name) {
        if (currentUserPort.getCurrentUserRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Admin access required");
        }

        userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        Project project = Project.create(UUID.randomUUID(), userId, name);
        Project saved = projectRepository.save(project);
        return new ProjectDto(saved.getId(), saved.getName(), saved.getStatus());
    }
}
