package com.example.empleabilidad.application;

import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.service.UpdateProjectService;
import com.example.empleabilidad.domain.exception.ForbiddenException;
import com.example.empleabilidad.domain.model.Project;
import com.example.empleabilidad.domain.model.ProjectStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateProjectServiceTest {
    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private CurrentUserPort currentUserPort;

    @Test
    void UpdateProject_ByNonOwner_ShouldFail() {
        UUID projectId = UUID.randomUUID();
        Project project = new Project(projectId, UUID.randomUUID(), "Project", ProjectStatus.DRAFT, false);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(currentUserPort.getCurrentUserId()).thenReturn(UUID.randomUUID());

        UpdateProjectService service = new UpdateProjectService(projectRepository, currentUserPort);

        assertThatThrownBy(() -> service.rename(projectId, "New"))
                .isInstanceOf(ForbiddenException.class);
    }
}
