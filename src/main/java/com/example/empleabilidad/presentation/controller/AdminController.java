package com.example.empleabilidad.presentation.controller;

import com.example.empleabilidad.application.dto.ProjectDto;
import com.example.empleabilidad.application.dto.ProjectViewDto;
import com.example.empleabilidad.application.dto.UserDto;
import com.example.empleabilidad.application.port.in.CreateProjectForUserUseCase;
import com.example.empleabilidad.application.port.in.ListUserProjectsUseCase;
import com.example.empleabilidad.application.port.in.ListUsersUseCase;
import com.example.empleabilidad.presentation.model.CreateProjectRequest;
import com.example.empleabilidad.presentation.model.ProjectResponse;
import com.example.empleabilidad.presentation.model.UserResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final ListUsersUseCase listUsersUseCase;
    private final ListUserProjectsUseCase listUserProjectsUseCase;
    private final CreateProjectForUserUseCase createProjectForUserUseCase;

    public AdminController(ListUsersUseCase listUsersUseCase,
                           ListUserProjectsUseCase listUserProjectsUseCase,
                           CreateProjectForUserUseCase createProjectForUserUseCase) {
        this.listUsersUseCase = listUsersUseCase;
        this.listUserProjectsUseCase = listUserProjectsUseCase;
        this.createProjectForUserUseCase = createProjectForUserUseCase;
    }

    @GetMapping("/users")
    public List<UserResponse> listUsers() {
        List<UserDto> users = listUsersUseCase.list();
        return users.stream()
                .map(user -> new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole()))
                .collect(Collectors.toList());
    }

    @GetMapping("/users/{id}/projects")
    public List<ProjectResponse> listUserProjects(@PathVariable("id") UUID userId) {
        List<ProjectViewDto> projects = listUserProjectsUseCase.list(userId);
        return projects.stream()
                .map(project -> new ProjectResponse(project.getId(), project.getName(), project.getStatus(), project.getProgressStatus()))
                .collect(Collectors.toList());
    }

    @PostMapping("/users/{id}/projects")
    public ProjectResponse createProjectForUser(@PathVariable("id") UUID userId,
                                                @Valid @RequestBody CreateProjectRequest request) {
        ProjectDto dto = createProjectForUserUseCase.create(userId, request.getName());
        return new ProjectResponse(dto.getId(), dto.getName(), dto.getStatus(), "Undone");
    }
}
