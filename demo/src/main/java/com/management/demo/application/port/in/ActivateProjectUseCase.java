package com.management.demo.application.port.in;

import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.UserId;

public interface ActivateProjectUseCase {

    Project activateProject(ActivateProjectCommand command);

    record ActivateProjectCommand(ProjectId projectId, UserId requesterId) {
        public ActivateProjectCommand {
            if (projectId == null) {
                throw new IllegalArgumentException("Project ID cannot be null");
            }
            if (requesterId == null) {
                throw new IllegalArgumentException("Requester ID cannot be null");
            }
        }
    }
}
