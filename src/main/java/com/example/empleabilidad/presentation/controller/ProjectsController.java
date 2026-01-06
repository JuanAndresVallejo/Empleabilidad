package com.example.empleabilidad.presentation.controller;

import com.example.empleabilidad.application.dto.ProjectDto;
import com.example.empleabilidad.application.dto.ProjectViewDto;
import com.example.empleabilidad.application.dto.TaskViewDto;
import com.example.empleabilidad.application.port.in.ActivateProjectUseCase;
import com.example.empleabilidad.application.port.in.CreateProjectUseCase;
import com.example.empleabilidad.application.port.in.DeleteProjectUseCase;
import com.example.empleabilidad.application.port.in.ListProjectsUseCase;
import com.example.empleabilidad.application.port.in.ListProjectTasksUseCase;
import com.example.empleabilidad.application.port.in.UpdateProjectUseCase;
import com.example.empleabilidad.presentation.model.CreateProjectRequest;
import com.example.empleabilidad.presentation.model.ProjectResponse;
import com.example.empleabilidad.presentation.model.TaskResponse;
import com.example.empleabilidad.presentation.model.UpdateProjectRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/projects")
public class ProjectsController {
    private final CreateProjectUseCase createProjectUseCase;
    private final ListProjectsUseCase listProjectsUseCase;
    private final ActivateProjectUseCase activateProjectUseCase;
    private final UpdateProjectUseCase updateProjectUseCase;
    private final DeleteProjectUseCase deleteProjectUseCase;
    private final ListProjectTasksUseCase listProjectTasksUseCase;

    public ProjectsController(CreateProjectUseCase createProjectUseCase,
                              ListProjectsUseCase listProjectsUseCase,
                              ActivateProjectUseCase activateProjectUseCase,
                              UpdateProjectUseCase updateProjectUseCase,
                              DeleteProjectUseCase deleteProjectUseCase,
                              ListProjectTasksUseCase listProjectTasksUseCase) {
        this.createProjectUseCase = createProjectUseCase;
        this.listProjectsUseCase = listProjectsUseCase;
        this.activateProjectUseCase = activateProjectUseCase;
        this.updateProjectUseCase = updateProjectUseCase;
        this.deleteProjectUseCase = deleteProjectUseCase;
        this.listProjectTasksUseCase = listProjectTasksUseCase;
    }

    @PostMapping
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request) {
        ProjectDto dto = createProjectUseCase.create(request.getName());
        return new ProjectResponse(dto.getId(), dto.getName(), dto.getStatus(), "Undone");
    }

    @GetMapping
    public List<ProjectResponse> list() {
        return listProjectsUseCase.list().stream()
                .map(dto -> new ProjectResponse(dto.getId(), dto.getName(), dto.getStatus(), dto.getProgressStatus()))
                .collect(Collectors.toList());
    }

    @PatchMapping("/{id}/activate")
    public ProjectResponse activate(@PathVariable("id") UUID id) {
        ProjectDto dto = activateProjectUseCase.activate(id);
        return new ProjectResponse(dto.getId(), dto.getName(), dto.getStatus(), "In Progress");
    }

    @PatchMapping("/{id}")
    public ProjectResponse rename(@PathVariable("id") UUID id, @Valid @RequestBody UpdateProjectRequest request) {
        ProjectDto dto = updateProjectUseCase.rename(id, request.getName());
        return new ProjectResponse(dto.getId(), dto.getName(), dto.getStatus(), "Undone");
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") UUID id) {
        deleteProjectUseCase.delete(id);
    }

    @GetMapping("/{id}/tasks")
    public List<TaskResponse> listTasks(@PathVariable("id") UUID id) {
        List<TaskViewDto> tasks = listProjectTasksUseCase.list(id);
        return tasks.stream()
                .map(task -> new TaskResponse(task.getId(), task.getProjectId(), task.getTitle(), task.isCompleted()))
                .collect(Collectors.toList());
    }
}
