package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.dto.TaskDto;
import com.example.empleabilidad.application.port.in.UpdateTaskUseCase;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.domain.exception.ConflictException;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.exception.NotFoundException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.Task;
import com.example.empleabilidad.domain.model.UserRole;

import java.util.UUID;

public class UpdateTaskService implements UpdateTaskUseCase {
    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public UpdateTaskService(TaskRepositoryPort taskRepository,
                             ProjectRepositoryPort projectRepository,
                             CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public TaskDto updateTitle(UUID taskId, String title) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));

        if (task.isCompleted()) {
            throw new ConflictException("Completed tasks cannot be modified");
        }

        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new NotFoundException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        UserRole role = currentUserPort.getCurrentUserRole();
        if (role != UserRole.ADMIN && !project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot modify this task");
        }

        task.setTitle(title);
        Task saved = taskRepository.save(task);
        return new TaskDto(saved.getId(), saved.getProjectId(), saved.getTitle(), saved.isCompleted());
    }
}
