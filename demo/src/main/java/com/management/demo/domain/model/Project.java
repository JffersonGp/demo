package com.management.demo.domain.model;

import com.management.demo.domain.exception.ProjectCannotBeActivatedException;
import com.management.demo.domain.exception.UnauthorizedOperationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Project {
    private final ProjectId id;
    private final UserId ownerId;
    private final String name;
    private ProjectStatus status;
    private boolean deleted;
    private final List<Task> tasks;

    public Project(ProjectId id, UserId ownerId, String name, ProjectStatus status, boolean deleted) {
        this.id = Objects.requireNonNull(id, "Project ID cannot be null");
        this.ownerId = Objects.requireNonNull(ownerId, "Owner ID cannot be null");
        this.name = validateName(name);
        this.status = Objects.requireNonNull(status, "Status cannot be null");
        this.deleted = deleted;
        this.tasks = new ArrayList<>();
    }

    public static Project create(UserId ownerId, String name) {
        return new Project(ProjectId.generate(), ownerId, name, ProjectStatus.DRAFT, false);
    }

    public void activate(UserId requesterId) {
        validateOwnership(requesterId);
        validateCanBeActivated();
        this.status = ProjectStatus.ACTIVE;
    }

    public void addTask(Task task) {
        if (!task.getProjectId().equals(this.id)) {
            throw new IllegalArgumentException("Task does not belong to this project");
        }
        this.tasks.add(task);
    }

    public void softDelete(UserId requesterId) {
        validateOwnership(requesterId);
        this.deleted = true;
    }

    private void validateOwnership(UserId requesterId) {
        if (!this.ownerId.equals(requesterId)) {
            throw new UnauthorizedOperationException("Only the owner can modify this project");
        }
    }

    private void validateCanBeActivated() {
        if (hasActiveTasks()) {
            return;
        }
        throw new ProjectCannotBeActivatedException("Project cannot be activated without active tasks");
    }

    private boolean hasActiveTasks() {
        return tasks.stream()
                .anyMatch(task -> !task.isDeleted() && !task.isCompleted());
    }

    private String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be null or empty");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Project name cannot exceed 100 characters");
        }
        return name.trim();
    }

    // Getters
    public ProjectId getId() {
        return id;
    }

    public UserId getOwnerId() {
        return ownerId;
    }

    public String getName() {
        return name;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public List<Task> getTasks() {
        return Collections.unmodifiableList(tasks);
    }

    public boolean isActive() {
        return status == ProjectStatus.ACTIVE;
    }

    public boolean isDraft() {
        return status == ProjectStatus.DRAFT;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Project project = (Project) obj;
        return Objects.equals(id, project.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Project{" +
                "id=" + id +
                ", ownerId=" + ownerId +
                ", name='" + name + '\'' +
                ", status=" + status +
                ", deleted=" + deleted +
                '}';
    }
}
