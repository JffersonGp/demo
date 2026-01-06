package com.management.demo.application;

import com.management.demo.application.port.out.AuditLogPort;
import com.management.demo.application.port.out.NotificationPort;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.application.service.ActivateProjectService;
import com.management.demo.domain.exception.ProjectCannotBeActivatedException;
import com.management.demo.domain.exception.UnauthorizedOperationException;
import com.management.demo.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActivateProjectServiceTest {

    @Mock
    private ProjectRepositoryPort projectRepository;

    @Mock
    private TaskRepositoryPort taskRepository;

    @Mock
    private AuditLogPort auditLog;

    @Mock
    private NotificationPort notification;

    private ActivateProjectService service;
    private UserId ownerId;
    private UserId otherUserId;
    private ProjectId projectId;
    private Project project;

    @BeforeEach
    void setUp() {
        service = new ActivateProjectService(projectRepository, taskRepository, auditLog, notification);
        ownerId = UserId.generate();
        otherUserId = UserId.generate();
        projectId = ProjectId.generate();
        project = new Project(projectId, ownerId, "Test Project", ProjectStatus.DRAFT, false);
    }

    @Test
    void activateProject_WithTasks_ShouldSucceed() {
        // Given
        Task activeTask = Task.create(projectId, "Active Task");

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.findByProjectIdAndDeletedFalse(projectId))
            .thenReturn(List.of(activeTask));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        var command = new ActivateProjectService.ActivateProjectCommand(projectId, ownerId);

        // When
        Project result = service.activateProject(command);

        // Then
        assertEquals(ProjectStatus.ACTIVE, result.getStatus());
        verify(auditLog).logProjectActivation(projectId.toString(), ownerId.toString());
        verify(notification).notifyProjectActivation(
            projectId.toString(),
            project.getName(),
            ownerId.toString()
        );
    }

    @Test
    void activateProject_WithoutTasks_ShouldFail() {
        // Given
        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.findByProjectIdAndDeletedFalse(projectId))
            .thenReturn(List.of()); // No tasks

        var command = new ActivateProjectService.ActivateProjectCommand(projectId, ownerId);

        // When & Then
        assertThrows(ProjectCannotBeActivatedException.class,
            () -> service.activateProject(command));

        verify(auditLog, never()).logProjectActivation(any(), any());
        verify(notification, never()).notifyProjectActivation(any(), any(), any());
    }

    @Test
    void activateProject_ByNonOwner_ShouldFail() {
        // Given
        Task activeTask = Task.create(projectId, "Active Task");

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(taskRepository.findByProjectIdAndDeletedFalse(projectId))
            .thenReturn(List.of(activeTask));

        var command = new ActivateProjectService.ActivateProjectCommand(projectId, otherUserId);

        // When & Then
        assertThrows(UnauthorizedOperationException.class,
            () -> service.activateProject(command));

        verify(auditLog, never()).logProjectActivation(any(), any());
        verify(notification, never()).notifyProjectActivation(any(), any(), any());
    }
}
