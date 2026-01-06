package com.management.demo.application;

import com.management.demo.application.port.out.AuditLogPort;
import com.management.demo.application.port.out.NotificationPort;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.application.service.CompleteTaskService;
import com.management.demo.domain.exception.TaskAlreadyCompletedException;
import com.management.demo.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompleteTaskServiceTest {

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private AuditLogPort auditLog;

    @Mock
    private NotificationPort notification;

    private CompleteTaskService service;
    private UserId ownerId;
    private ProjectId projectId;
    private TaskId taskId;
    private Task task;
    private Project project;

    @BeforeEach
    void setUp() {
        service = new CompleteTaskService(taskRepository, projectRepository, auditLog, notification);
        ownerId = UserId.generate();
        projectId = ProjectId.generate();
        taskId = TaskId.generate();
        task = new Task(taskId, projectId, "Test Task", false, false);
        project = new Project(projectId, ownerId, "Test Project", ProjectStatus.ACTIVE, false);
    }

    @Test
    void completeTask_AlreadyCompleted_ShouldFail() {
        // Given
        Task completedTask = new Task(taskId, projectId, "Test Task", true, false);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(completedTask));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        var command = new CompleteTaskService.CompleteTaskCommand(taskId, ownerId);

        // When & Then
        assertThrows(TaskAlreadyCompletedException.class,
            () -> service.completeTask(command));

        verify(auditLog, never()).logTaskCompletion(any(), any(), any());
        verify(notification, never()).notifyTaskCompletion(any(), any(), any(), any());
    }

    @Test
    void completeTask_ShouldGenerateAuditAndNotification() {
        // Given
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        var command = new CompleteTaskService.CompleteTaskCommand(taskId, ownerId);

        // When
        Task result = service.completeTask(command);

        // Then
        assertTrue(result.isCompleted());
        verify(auditLog).logTaskCompletion(
            taskId.toString(),
            ownerId.toString(),
            projectId.toString()
        );
        verify(notification).notifyTaskCompletion(
            taskId.toString(),
            task.getTitle(),
            projectId.toString(),
            project.getName()
        );
    }
}
