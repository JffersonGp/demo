package com.management.demo.application.port.in;

import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.UserId;

public interface CreateTaskUseCase {

    Task createTask(CreateTaskCommand command);

    record CreateTaskCommand(ProjectId projectId, String title, UserId requesterId) {
        public CreateTaskCommand {
            if (projectId == null) {
                throw new IllegalArgumentException("Project ID cannot be null");
            }
            if (title == null || title.trim().isEmpty()) {
                throw new IllegalArgumentException("Task title cannot be null or empty");
            }
            if (requesterId == null) {
                throw new IllegalArgumentException("Requester ID cannot be null");
            }
        }
    }
}
