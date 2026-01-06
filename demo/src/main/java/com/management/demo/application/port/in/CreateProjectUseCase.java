package com.management.demo.application.port.in;

import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.UserId;

public interface CreateProjectUseCase {

    Project createProject(CreateProjectCommand command);

    record CreateProjectCommand(UserId ownerId, String name) {
        public CreateProjectCommand {
            if (ownerId == null) {
                throw new IllegalArgumentException("Owner ID cannot be null");
            }
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Project name cannot be null or empty");
            }
        }
    }
}
