package com.management.demo.application.port.in;

import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.UserId;

public interface DeleteProjectUseCase {

    void deleteProject(DeleteProjectCommand command);

    record DeleteProjectCommand(ProjectId projectId, UserId requesterId) {
        public DeleteProjectCommand {
            if (projectId == null) {
                throw new IllegalArgumentException("Project ID cannot be null");
            }
            if (requesterId == null) {
                throw new IllegalArgumentException("Requester ID cannot be null");
            }
        }
    }
}
