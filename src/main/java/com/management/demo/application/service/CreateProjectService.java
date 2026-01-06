package com.management.demo.application.service;

import com.management.demo.application.port.in.CreateProjectUseCase;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.domain.model.Project;

public class CreateProjectService implements CreateProjectUseCase {

    private final ProjectRepositoryPort projectRepository;

    public CreateProjectService(ProjectRepositoryPort projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public Project createProject(CreateProjectCommand command) {
        Project project = Project.create(command.ownerId(), command.name());
        return projectRepository.save(project);
    }
}
