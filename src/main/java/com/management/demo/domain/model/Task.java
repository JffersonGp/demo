package com.management.demo.domain.model;

import com.management.demo.domain.exception.TaskAlreadyCompletedException;
import com.management.demo.domain.exception.UnauthorizedOperationException;

import java.util.Objects;

public class Task {
    private final TaskId id;
    private final ProjectId projectId;
    private final String title;
    private boolean completed;
    private boolean deleted;

    public Task(TaskId id, ProjectId projectId, String title, boolean completed, boolean deleted) {
        this.id = Objects.requireNonNull(id, "Task ID cannot be null");
        this.projectId = Objects.requireNonNull(projectId, "Project ID cannot be null");
        this.title = validateTitle(title);
        this.completed = completed;
        this.deleted = deleted;
    }

    public static Task create(ProjectId projectId, String title) {
        return new Task(TaskId.generate(), projectId, title, false, false);
    }

    public void complete() {
        if (completed) {
            throw new TaskAlreadyCompletedException("Task is already completed");
        }
        this.completed = true;
    }

    public void softDelete() {
        this.deleted = true;
    }

    private String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
        if (title.length() > 255) {
            throw new IllegalArgumentException("Task title cannot exceed 255 characters");
        }
        return title.trim();
    }

    // Getters
    public TaskId getId() {
        return id;
    }

    public ProjectId getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean isDeleted() {
        return deleted;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Task task = (Task) obj;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", projectId=" + projectId +
                ", title='" + title + '\'' +
                ", completed=" + completed +
                ", deleted=" + deleted +
                '}';
    }
}
