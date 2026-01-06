package com.example.empleabilidad.application.service;

import com.example.empleabilidad.application.port.in.DeleteTaskUseCase;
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

public class DeleteTaskService implements DeleteTaskUseCase {
    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final CurrentUserPort currentUserPort;

    public DeleteTaskService(TaskRepositoryPort taskRepository,
                             ProjectRepositoryPort projectRepository,
                             CurrentUserPort currentUserPort) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.currentUserPort = currentUserPort;
    }

    @Override
    public void delete(UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found"));

        if (task.isCompleted()) {
            throw new ConflictException("Completed tasks cannot be deleted");
        }

        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new NotFoundException("Project not found"));

        UUID currentUserId = currentUserPort.getCurrentUserId();
        UserRole role = currentUserPort.getCurrentUserRole();
        if (role != UserRole.ADMIN && !project.getOwnerId().equals(currentUserId)) {
            throw new ForbiddenException("You cannot delete this task");
        }

        task.markDeleted();
        taskRepository.save(task);
    }
}
