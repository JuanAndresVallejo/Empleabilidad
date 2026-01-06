package com.example.empleabilidad.infrastructure.config;

import com.example.empleabilidad.application.port.in.ActivateProjectUseCase;
import com.example.empleabilidad.application.port.in.AuthUseCase;
import com.example.empleabilidad.application.port.in.CompleteTaskUseCase;
import com.example.empleabilidad.application.port.in.CreateProjectUseCase;
import com.example.empleabilidad.application.port.in.CreateProjectForUserUseCase;
import com.example.empleabilidad.application.port.in.CreateTaskUseCase;
import com.example.empleabilidad.application.port.in.DeleteProjectUseCase;
import com.example.empleabilidad.application.port.in.DeleteTaskUseCase;
import com.example.empleabilidad.application.port.in.ListProjectsUseCase;
import com.example.empleabilidad.application.port.in.ListAuditUseCase;
import com.example.empleabilidad.application.port.in.ListProjectTasksUseCase;
import com.example.empleabilidad.application.port.in.ListUserProjectsUseCase;
import com.example.empleabilidad.application.port.in.ListUsersUseCase;
import com.example.empleabilidad.application.port.in.UpdateProjectUseCase;
import com.example.empleabilidad.application.port.in.UpdateTaskUseCase;
import com.example.empleabilidad.application.port.out.AuditLogPort;
import com.example.empleabilidad.application.port.out.AuditLogRepositoryPort;
import com.example.empleabilidad.application.port.out.CurrentUserPort;
import com.example.empleabilidad.application.port.out.NotificationPort;
import com.example.empleabilidad.application.port.out.PasswordEncoderPort;
import com.example.empleabilidad.application.port.out.ProjectRepositoryPort;
import com.example.empleabilidad.application.port.out.TaskRepositoryPort;
import com.example.empleabilidad.application.port.out.TokenServicePort;
import com.example.empleabilidad.application.port.out.UserRepositoryPort;
import com.example.empleabilidad.application.service.ActivateProjectService;
import com.example.empleabilidad.application.service.AuthService;
import com.example.empleabilidad.application.service.CompleteTaskService;
import com.example.empleabilidad.application.service.CreateProjectService;
import com.example.empleabilidad.application.service.CreateProjectForUserService;
import com.example.empleabilidad.application.service.CreateTaskService;
import com.example.empleabilidad.application.service.ListProjectsService;
import com.example.empleabilidad.application.service.ListAuditService;
import com.example.empleabilidad.application.service.ListProjectTasksService;
import com.example.empleabilidad.application.service.ListUserProjectsService;
import com.example.empleabilidad.application.service.ListUsersService;
import com.example.empleabilidad.application.service.DeleteProjectService;
import com.example.empleabilidad.application.service.DeleteTaskService;
import com.example.empleabilidad.application.service.UpdateProjectService;
import com.example.empleabilidad.application.service.UpdateTaskService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationBeansConfig {
    @Bean
    public CreateProjectUseCase createProjectUseCase(ProjectRepositoryPort projectRepository,
                                                     CurrentUserPort currentUserPort) {
        return new CreateProjectService(projectRepository, currentUserPort);
    }

    @Bean
    public CreateProjectForUserUseCase createProjectForUserUseCase(ProjectRepositoryPort projectRepository,
                                                                   UserRepositoryPort userRepository,
                                                                   CurrentUserPort currentUserPort) {
        return new CreateProjectForUserService(projectRepository, userRepository, currentUserPort);
    }

    @Bean
    public ActivateProjectUseCase activateProjectUseCase(ProjectRepositoryPort projectRepository,
                                                         TaskRepositoryPort taskRepository,
                                                         AuditLogPort auditLogPort,
                                                         NotificationPort notificationPort,
                                                         CurrentUserPort currentUserPort) {
        return new ActivateProjectService(projectRepository, taskRepository, auditLogPort, notificationPort, currentUserPort);
    }

    @Bean
    public CreateTaskUseCase createTaskUseCase(TaskRepositoryPort taskRepository,
                                               ProjectRepositoryPort projectRepository,
                                               CurrentUserPort currentUserPort) {
        return new CreateTaskService(taskRepository, projectRepository, currentUserPort);
    }

    @Bean
    public DeleteProjectUseCase deleteProjectUseCase(ProjectRepositoryPort projectRepository,
                                                     CurrentUserPort currentUserPort) {
        return new DeleteProjectService(projectRepository, currentUserPort);
    }

    @Bean
    public DeleteTaskUseCase deleteTaskUseCase(TaskRepositoryPort taskRepository,
                                               ProjectRepositoryPort projectRepository,
                                               CurrentUserPort currentUserPort) {
        return new DeleteTaskService(taskRepository, projectRepository, currentUserPort);
    }

    @Bean
    public UpdateProjectUseCase updateProjectUseCase(ProjectRepositoryPort projectRepository,
                                                     CurrentUserPort currentUserPort) {
        return new UpdateProjectService(projectRepository, currentUserPort);
    }

    @Bean
    public UpdateTaskUseCase updateTaskUseCase(TaskRepositoryPort taskRepository,
                                               ProjectRepositoryPort projectRepository,
                                               CurrentUserPort currentUserPort) {
        return new UpdateTaskService(taskRepository, projectRepository, currentUserPort);
    }

    @Bean
    public CompleteTaskUseCase completeTaskUseCase(TaskRepositoryPort taskRepository,
                                                   ProjectRepositoryPort projectRepository,
                                                   AuditLogPort auditLogPort,
                                                   NotificationPort notificationPort,
                                                   CurrentUserPort currentUserPort) {
        return new CompleteTaskService(taskRepository, projectRepository, auditLogPort, notificationPort, currentUserPort);
    }

    @Bean
    public ListProjectsUseCase listProjectsUseCase(ProjectRepositoryPort projectRepository,
                                                   TaskRepositoryPort taskRepository,
                                                   CurrentUserPort currentUserPort) {
        return new ListProjectsService(projectRepository, taskRepository, currentUserPort);
    }

    @Bean
    public ListAuditUseCase listAuditUseCase(AuditLogRepositoryPort auditLogRepository, CurrentUserPort currentUserPort) {
        return new ListAuditService(auditLogRepository, currentUserPort);
    }

    @Bean
    public ListProjectTasksUseCase listProjectTasksUseCase(TaskRepositoryPort taskRepository,
                                                           ProjectRepositoryPort projectRepository,
                                                           CurrentUserPort currentUserPort) {
        return new ListProjectTasksService(taskRepository, projectRepository, currentUserPort);
    }

    @Bean
    public ListUsersUseCase listUsersUseCase(UserRepositoryPort userRepository, CurrentUserPort currentUserPort) {
        return new ListUsersService(userRepository, currentUserPort);
    }

    @Bean
    public ListUserProjectsUseCase listUserProjectsUseCase(ProjectRepositoryPort projectRepository,
                                                           TaskRepositoryPort taskRepository,
                                                           CurrentUserPort currentUserPort) {
        return new ListUserProjectsService(projectRepository, taskRepository, currentUserPort);
    }

    @Bean
    public AuthUseCase authUseCase(UserRepositoryPort userRepository,
                                   PasswordEncoderPort passwordEncoder,
                                   TokenServicePort tokenService,
                                   com.example.empleabilidad.application.port.out.RefreshTokenRepositoryPort refreshTokenRepository,
                                   com.example.empleabilidad.application.port.out.ClockPort clockPort) {
        return new AuthService(userRepository, passwordEncoder, tokenService, refreshTokenRepository, clockPort);
    }
}
