package com.management.demo.infrastructure.adapter.in.web.controller;

import com.management.demo.application.port.in.ActivateProjectUseCase;
import com.management.demo.application.port.in.CreateProjectUseCase;
import com.management.demo.application.port.in.DeleteProjectUseCase;
import com.management.demo.application.port.in.GetProjectsUseCase;
import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.ProjectId;
import com.management.demo.infrastructure.adapter.in.web.dto.CreateProjectRequest;
import com.management.demo.infrastructure.adapter.in.web.dto.ProjectResponse;
import com.management.demo.infrastructure.security.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Project management API")
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

        private final CreateProjectUseCase createProjectUseCase;
        private final ActivateProjectUseCase activateProjectUseCase;
        private final GetProjectsUseCase getProjectsUseCase;
        private final DeleteProjectUseCase deleteProjectUseCase;
        private final CurrentUserService currentUserService;

        public ProjectController(CreateProjectUseCase createProjectUseCase,
                        ActivateProjectUseCase activateProjectUseCase,
                        GetProjectsUseCase getProjectsUseCase,
                        DeleteProjectUseCase deleteProjectUseCase,
                        CurrentUserService currentUserService) {
                this.createProjectUseCase = createProjectUseCase;
                this.activateProjectUseCase = activateProjectUseCase;
                this.getProjectsUseCase = getProjectsUseCase;
                this.deleteProjectUseCase = deleteProjectUseCase;
                this.currentUserService = currentUserService;
        }

        @PostMapping
        @PreAuthorize("hasRole('USER')")
        @Operation(summary = "Create a new project")
        public ResponseEntity<?> createProject(@Valid @RequestBody CreateProjectRequest request) {
                try {
                        var userId = currentUserService.getCurrentUserId()
                                        .orElseThrow(() -> new RuntimeException("User not authenticated"));

                        var command = new CreateProjectUseCase.CreateProjectCommand(userId, request.name());
                        Project project = createProjectUseCase.createProject(command);

                        return ResponseEntity.status(HttpStatus.CREATED)
                                        .body(mapToResponse(project));
                } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .body(java.util.Map.of(
                                                        "message", "Error creating project: " + e.getMessage(),
                                                        "error", e.getClass().getName()));
                }
        }

        @GetMapping
        @PreAuthorize("hasRole('USER')")
        @Operation(summary = "Get user's projects")
        public ResponseEntity<List<ProjectResponse>> getUserProjects() {
                var userId = currentUserService.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not authenticated"));

                List<Project> projects = getProjectsUseCase.getUserProjects(userId);
                List<ProjectResponse> response = projects.stream()
                                .map(this::mapToResponse)
                                .toList();

                return ResponseEntity.ok(response);
        }

        @PatchMapping("/{id}/activate")
        @PreAuthorize("hasRole('USER')")
        @Operation(summary = "Activate a project")
        public ResponseEntity<ProjectResponse> activateProject(@PathVariable String id) {
                var userId = currentUserService.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not authenticated"));

                var command = new ActivateProjectUseCase.ActivateProjectCommand(
                                ProjectId.of(id), userId);

                Project project = activateProjectUseCase.activateProject(command);

                return ResponseEntity.ok(mapToResponse(project));
        }

        @DeleteMapping("/{id}")
        @PreAuthorize("hasRole('USER')")
        @Operation(summary = "Delete a project")
        public ResponseEntity<Void> deleteProject(@PathVariable String id) {
                var userId = currentUserService.getCurrentUserId()
                                .orElseThrow(() -> new RuntimeException("User not authenticated"));

                var command = new DeleteProjectUseCase.DeleteProjectCommand(
                                ProjectId.of(id), userId);

                deleteProjectUseCase.deleteProject(command);

                return ResponseEntity.noContent().build();
        }

        private ProjectResponse mapToResponse(Project project) {
                return new ProjectResponse(
                                project.getId().toString(),
                                project.getName(),
                                project.getStatus().toString(),
                                project.getTasks().size(),
                                (int) project.getTasks().stream().mapToInt(task -> task.isCompleted() ? 1 : 0).sum());
        }
}
