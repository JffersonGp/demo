package com.management.demo.infrastructure.config;

import com.management.demo.application.port.in.ActivateProjectUseCase;
import com.management.demo.application.port.in.CompleteTaskUseCase;
import com.management.demo.application.port.in.CreateProjectUseCase;
import com.management.demo.application.port.in.CreateTaskUseCase;
import com.management.demo.application.port.in.GetProjectsUseCase;
import com.management.demo.application.port.out.AuditLogPort;
import com.management.demo.application.port.out.NotificationPort;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.application.service.ActivateProjectService;
import com.management.demo.application.service.CompleteTaskService;
import com.management.demo.application.service.CreateProjectService;
import com.management.demo.application.service.CreateTaskService;
import com.management.demo.application.service.DeleteTaskService;
import com.management.demo.application.service.GetProjectTasksService;
import com.management.demo.application.service.GetProjectsService;
import com.management.demo.application.port.in.DeleteTaskUseCase;
import com.management.demo.application.port.in.GetProjectTasksUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateProjectUseCase createProjectUseCase(ProjectRepositoryPort projectRepository) {
        return new CreateProjectService(projectRepository);
    }

    @Bean
    public ActivateProjectUseCase activateProjectUseCase(ProjectRepositoryPort projectRepository,
            TaskRepositoryPort taskRepository,
            AuditLogPort auditLog,
            NotificationPort notification) {
        return new ActivateProjectService(projectRepository, taskRepository, auditLog, notification);
    }

    @Bean
    public CreateTaskUseCase createTaskUseCase(TaskRepositoryPort taskRepository,
            ProjectRepositoryPort projectRepository) {
        return new CreateTaskService(taskRepository, projectRepository);
    }

    @Bean
    public CompleteTaskUseCase completeTaskUseCase(TaskRepositoryPort taskRepository,
            ProjectRepositoryPort projectRepository,
            AuditLogPort auditLog,
            NotificationPort notification) {
        return new CompleteTaskService(taskRepository, projectRepository, auditLog, notification);
    }

    @Bean
    public GetProjectsUseCase getProjectsUseCase(ProjectRepositoryPort projectRepository,
            TaskRepositoryPort taskRepository) {
        return new GetProjectsService(projectRepository, taskRepository);
    }

    @Bean
    public GetProjectTasksUseCase getProjectTasksUseCase(TaskRepositoryPort taskRepository) {
        return new GetProjectTasksService(taskRepository);
    }

    @Bean
    public DeleteTaskUseCase deleteTaskUseCase(TaskRepositoryPort taskRepository,
            ProjectRepositoryPort projectRepository) {
        return new DeleteTaskService(taskRepository, projectRepository);
    }

    @Bean
    public com.management.demo.application.port.in.DeleteProjectUseCase deleteProjectUseCase(
            ProjectRepositoryPort projectRepository) {
        return new com.management.demo.application.service.DeleteProjectService(projectRepository);
    }
}
