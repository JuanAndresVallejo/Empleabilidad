package com.example.empleabilidad.presentation.controller;

import com.example.empleabilidad.application.dto.TaskDto;
import com.example.empleabilidad.application.port.in.CompleteTaskUseCase;
import com.example.empleabilidad.application.port.in.CreateTaskUseCase;
import com.example.empleabilidad.application.port.in.DeleteTaskUseCase;
import com.example.empleabilidad.application.port.in.UpdateTaskUseCase;
import com.example.empleabilidad.presentation.model.CreateTaskRequest;
import com.example.empleabilidad.presentation.model.TaskResponse;
import com.example.empleabilidad.presentation.model.UpdateTaskRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class TasksController {
    private final CreateTaskUseCase createTaskUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;
    private final UpdateTaskUseCase updateTaskUseCase;
    private final DeleteTaskUseCase deleteTaskUseCase;

    public TasksController(CreateTaskUseCase createTaskUseCase,
                           CompleteTaskUseCase completeTaskUseCase,
                           UpdateTaskUseCase updateTaskUseCase,
                           DeleteTaskUseCase deleteTaskUseCase) {
        this.createTaskUseCase = createTaskUseCase;
        this.completeTaskUseCase = completeTaskUseCase;
        this.updateTaskUseCase = updateTaskUseCase;
        this.deleteTaskUseCase = deleteTaskUseCase;
    }

    @PostMapping("/projects/{projectId}/tasks")
    public TaskResponse create(@PathVariable("projectId") UUID projectId,
                               @Valid @RequestBody CreateTaskRequest request) {
        TaskDto dto = createTaskUseCase.create(projectId, request.getTitle());
        return new TaskResponse(dto.getId(), dto.getProjectId(), dto.getTitle(), dto.isCompleted());
    }

    @PatchMapping("/tasks/{id}/complete")
    public TaskResponse complete(@PathVariable("id") UUID id) {
        TaskDto dto = completeTaskUseCase.complete(id);
        return new TaskResponse(dto.getId(), dto.getProjectId(), dto.getTitle(), dto.isCompleted());
    }

    @PatchMapping("/tasks/{id}")
    public TaskResponse update(@PathVariable("id") UUID id, @Valid @RequestBody UpdateTaskRequest request) {
        TaskDto dto = updateTaskUseCase.updateTitle(id, request.getTitle());
        return new TaskResponse(dto.getId(), dto.getProjectId(), dto.getTitle(), dto.isCompleted());
    }

    @DeleteMapping("/tasks/{id}")
    public void delete(@PathVariable("id") UUID id) {
        deleteTaskUseCase.delete(id);
    }
}
