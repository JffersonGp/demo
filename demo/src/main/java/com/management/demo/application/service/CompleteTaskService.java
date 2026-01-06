package com.management.demo.application.service;

import com.management.demo.application.port.in.CompleteTaskUseCase;
import com.management.demo.application.port.out.AuditLogPort;
import com.management.demo.application.port.out.NotificationPort;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.Task;

public class CompleteTaskService implements CompleteTaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;
    private final AuditLogPort auditLog;
    private final NotificationPort notification;

    public CompleteTaskService(TaskRepositoryPort taskRepository,
                              ProjectRepositoryPort projectRepository,
                              AuditLogPort auditLog,
                              NotificationPort notification) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.auditLog = auditLog;
        this.notification = notification;
    }

    @Override
    public Task completeTask(CompleteTaskCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new IllegalArgumentException("Task not found"));

        // Verify project ownership
        Project project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        if (!project.getOwnerId().equals(command.requesterId())) {
            throw new IllegalArgumentException("Only the project owner can complete tasks");
        }

        task.complete();
        Task savedTask = taskRepository.save(task);

        // Generate audit and notification
        auditLog.logTaskCompletion(
            savedTask.getId().toString(),
            command.requesterId().toString(),
            savedTask.getProjectId().toString()
        );

        notification.notifyTaskCompletion(
            savedTask.getId().toString(),
            savedTask.getTitle(),
            project.getId().toString(),
            project.getName()
        );

        return savedTask;
    }
}
