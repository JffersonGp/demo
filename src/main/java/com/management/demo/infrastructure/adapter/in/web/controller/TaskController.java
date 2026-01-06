package com.management.demo.infrastructure.adapter.in.web.controller;

import com.management.demo.application.port.in.CompleteTaskUseCase;
import com.management.demo.application.port.in.CreateTaskUseCase;
import com.management.demo.application.port.in.DeleteTaskUseCase;
import com.management.demo.application.port.in.GetProjectTasksUseCase;
import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.TaskId;
import com.management.demo.infrastructure.adapter.in.web.dto.CreateTaskRequest;
import com.management.demo.infrastructure.adapter.in.web.dto.TaskResponse;
import com.management.demo.infrastructure.security.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Tasks", description = "Task management API")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final CompleteTaskUseCase completeTaskUseCase;
    private final GetProjectTasksUseCase getProjectTasksUseCase;
    private final DeleteTaskUseCase deleteTaskUseCase;
    private final CurrentUserService currentUserService;

    public TaskController(CreateTaskUseCase createTaskUseCase,
            CompleteTaskUseCase completeTaskUseCase,
            GetProjectTasksUseCase getProjectTasksUseCase,
            DeleteTaskUseCase deleteTaskUseCase,
            CurrentUserService currentUserService) {
        this.createTaskUseCase = createTaskUseCase;
        this.completeTaskUseCase = completeTaskUseCase;
        this.getProjectTasksUseCase = getProjectTasksUseCase;
        this.deleteTaskUseCase = deleteTaskUseCase;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create a new task in a project")
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable String projectId,
            @Valid @RequestBody CreateTaskRequest request) {

        var userId = currentUserService.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        var command = new CreateTaskUseCase.CreateTaskCommand(
                ProjectId.of(projectId), request.title(), userId);

        Task task = createTaskUseCase.createTask(command);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapToResponse(task));
    }

    @PatchMapping("/tasks/{id}/complete")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Complete a task")
    public ResponseEntity<TaskResponse> completeTask(@PathVariable String id) {
        var userId = currentUserService.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        var command = new CompleteTaskUseCase.CompleteTaskCommand(
                TaskId.of(id), userId);

        Task task = completeTaskUseCase.completeTask(command);

        return ResponseEntity.ok(mapToResponse(task));
    }

    @GetMapping("/projects/{projectId}/tasks")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get tasks for a project")
    public ResponseEntity<List<TaskResponse>> getProjectTasks(@PathVariable String projectId) {
        // We could verify project access here if needed, but for now we assume
        // the query will only return tasks if authorized logic is in place or
        // simplistic.
        // Ideally we should check if user is owner.

        List<Task> tasks = getProjectTasksUseCase.getProjectTasks(ProjectId.of(projectId));

        return ResponseEntity.ok(tasks.stream()
                .map(this::mapToResponse)
                .toList());
    }

    @DeleteMapping("/tasks/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Delete a task")
    public ResponseEntity<Void> deleteTask(@PathVariable String id) {
        var userId = currentUserService.getCurrentUserId()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        var command = new DeleteTaskUseCase.DeleteTaskCommand(
                TaskId.of(id), userId);

        deleteTaskUseCase.deleteTask(command);

        return ResponseEntity.noContent().build();
    }

    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId().toString(),
                task.getTitle(),
                task.isCompleted());
    }
}
