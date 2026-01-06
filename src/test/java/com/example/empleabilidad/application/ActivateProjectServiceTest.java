package com.example.empleabilidad.application;

import com.example.empleabilidad.application.port.out.AuditLogPort;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.NotificationPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.application.service.ActivateProjectService;
import com.example.empleabilidad.domain.exception.BadRequestException;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.ProjectStatus;
import com.example.empleabilidad.domain.model.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActivateProjectServiceTest {
    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private AuditLogPort auditLogPort;

    @Mock
    private NotificationPort notificationPort;

    @Mock
    private CurrentUserPort currentUserPort;

    @Test
    void ActivateProject_WithTasks_ShouldSucceed() {
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Project project = new Project(projectId, ownerId, "Demo", ProjectStatus.DRAFT, false);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.countNotDeletedByProjectId(projectId)).thenReturn(1L);
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(currentUserPort.getCurrentUserRole()).thenReturn(UserRole.USER);
        when(projectRepository.save(project)).thenReturn(project);

        ActivateProjectService service = new ActivateProjectService(
                projectRepository, taskRepository, auditLogPort, notificationPort, currentUserPort);

        service.activate(projectId);

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ProjectStatus.ACTIVE);
        verify(auditLogPort).register("PROJECT_ACTIVATED", projectId);
        verify(notificationPort).notify("Project activated: Demo");
    }

    @Test
    void ActivateProject_WithoutTasks_ShouldFail() {
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Project project = new Project(projectId, ownerId, "Demo", ProjectStatus.DRAFT, false);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.countNotDeletedByProjectId(projectId)).thenReturn(0L);
        when(currentUserPort.getCurrentUserId()).thenReturn(ownerId);
        when(currentUserPort.getCurrentUserRole()).thenReturn(UserRole.USER);

        ActivateProjectService service = new ActivateProjectService(
                projectRepository, taskRepository, auditLogPort, notificationPort, currentUserPort);

        assertThatThrownBy(() -> service.activate(projectId))
                .isInstanceOf(BadRequestException.class);

        verify(projectRepository, never()).save(project);
    }

    @Test
    void ActivateProject_ByNonOwner_ShouldFail() {
        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        Project project = new Project(projectId, ownerId, "Demo", ProjectStatus.DRAFT, false);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(UUID.randomUUID());
        when(currentUserPort.getCurrentUserRole()).thenReturn(UserRole.USER);

        ActivateProjectService service = new ActivateProjectService(
                projectRepository, taskRepository, auditLogPort, notificationPort, currentUserPort);

        assertThatThrownBy(() -> service.activate(projectId))
                .isInstanceOf(ForbiddenException.class);
    }
}
