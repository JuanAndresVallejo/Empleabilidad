package com.example.empleabilidad.application;

import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.application.service.DeleteTaskService;
import com.example.empleabilidad.domain.exception.ConflictException;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.ProjectStatus;
import com.example.empleabilidad.domain.model.Task;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeleteTaskServiceTest {
    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private CurrentUserPort currentUserPort;

    @Test
    void DeleteTask_Completed_ShouldFail() {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Task task = new Task(taskId, projectId, "Task", true, false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        DeleteTaskService service = new DeleteTaskService(taskRepository, projectRepository, currentUserPort);

        assertThatThrownBy(() -> service.delete(taskId))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void DeleteTask_ByNonOwner_ShouldFail() {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        Task task = new Task(taskId, projectId, "Task", false, false);
        Project project = new Project(projectId, UUID.randomUUID(), "Project", ProjectStatus.DRAFT, false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(UUID.randomUUID());

        DeleteTaskService service = new DeleteTaskService(taskRepository, projectRepository, currentUserPort);

        assertThatThrownBy(() -> service.delete(taskId))
                .isInstanceOf(ForbiddenException.class);
    }
}
