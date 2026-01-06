package com.management.demo.application.service;

import com.management.demo.application.port.in.DeleteProjectUseCase;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.domain.model.Project;

public class DeleteProjectService implements DeleteProjectUseCase {

    private final ProjectRepositoryPort projectRepository;

    public DeleteProjectService(ProjectRepositoryPort projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public void deleteProject(DeleteProjectCommand command) {
        Project project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        project.softDelete(command.requesterId());

        projectRepository.save(project);
    }
}
