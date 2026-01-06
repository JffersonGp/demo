package com.management.demo.application.service;

import com.management.demo.application.port.in.GetProjectsUseCase;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.UserId;

import java.util.List;

public class GetProjectsService implements GetProjectsUseCase {

    private final ProjectRepositoryPort projectRepository;
    private final TaskRepositoryPort taskRepository;

    public GetProjectsService(ProjectRepositoryPort projectRepository,
                             TaskRepositoryPort taskRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public List<Project> getUserProjects(UserId userId) {
        List<Project> projects = projectRepository.findByOwnerIdAndDeletedFalse(userId);

        // Load tasks for each project
        for (Project project : projects) {
            List<Task> tasks = taskRepository.findByProjectIdAndDeletedFalse(project.getId());
            tasks.forEach(project::addTask);
        }

        return projects;
    }
}
