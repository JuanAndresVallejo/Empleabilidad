package com.example.empleabilidad.application;

import com.example.empleabilidad.application.port.out.AuditLogPort;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.NotificationPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.application.service.CompleteTaskService;
import com.example.empleabilidad.domain.exception.ConflictException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.ProjectStatus;
import com.example.empleabilidad.domain.model.Task;
import com.example.empleabilidad.domain.model.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompleteTaskServiceTest {
    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private AuditLogPort auditLogPort;

    @Mock
    private NotificationPort notificationPort;

    @Mock
    private CurrentUserPort currentUserPort;

    @Test
    void CompleteTask_AlreadyCompleted_ShouldFail() {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Task task = new Task(taskId, projectId, "Task", true, false);
        Project project = new Project(projectId, ownerId, "Project", ProjectStatus.DRAFT, false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(currentUserPort.getCurrentUserRole()).thenReturn(UserRole.USER);

        CompleteTaskService service = new CompleteTaskService(
                taskRepository, projectRepository, auditLogPort, notificationPort, currentUserPort);

        assertThatThrownBy(() -> service.complete(taskId))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void CompleteTask_ShouldGenerateAuditAndNotification() {
        UUID taskId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Task task = new Task(taskId, projectId, "Task", false, false);
        Project project = new Project(projectId, ownerId, "Project", ProjectStatus.DRAFT, false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(currentUserPort.getCurrentUserRole()).thenReturn(UserRole.USER);
        when(taskRepository.save(task)).thenReturn(task);

        CompleteTaskService service = new CompleteTaskService(
                taskRepository, projectRepository, auditLogPort, notificationPort, currentUserPort);

        service.complete(taskId);

        assertThat(task.isCompleted()).isTrue();
        verify(auditLogPort).register("TASK_COMPLETED", taskId);
        verify(notificationPort).notify("Task completed: Task");
    }
}
