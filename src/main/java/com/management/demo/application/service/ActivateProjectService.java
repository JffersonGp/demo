package com.management.demo.application.service;

import com.management.demo.application.port.in.ActivateProjectUseCase;
import com.management.demo.application.port.out.AuditLogPort;
import com.management.demo.application.port.out.NotificationPort;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.Task;

import java.util.List;

public class ActivateProjectService implements ActivateProjectUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final TaskRepositoryPort taskRepository;
    private final AuditLogPort auditLog;
    private final NotificationPort notification;

    public ActivateProjectService(ProjectRepositoryPort projectRepository,
                                 TaskRepositoryPort taskRepository,
                                 AuditLogPort auditLog,
                                 NotificationPort notification) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.auditLog = auditLog;
        this.notification = notification;
    }

    @Override
    public Project activateProject(ActivateProjectCommand command) {
        Project project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        // Load tasks to check if project can be activated
        List<Task> tasks = taskRepository.findByProjectIdAndDeletedFalse(project.getId());
        tasks.forEach(project::addTask);

        project.activate(command.requesterId());
        Project savedProject = projectRepository.save(project);

        // Generate audit and notification
        auditLog.logProjectActivation(
            savedProject.getId().toString(),
            command.requesterId().toString()
        );

        notification.notifyProjectActivation(
            savedProject.getId().toString(),
            savedProject.getName(),
            savedProject.getOwnerId().toString()
        );

        return savedProject;
    }
}
