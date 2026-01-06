package com.management.demo.application.service;

import com.management.demo.application.port.in.CreateTaskUseCase;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.Task;

public class CreateTaskService implements CreateTaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;

    public CreateTaskService(TaskRepositoryPort taskRepository,
                           ProjectRepositoryPort projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    public Task createTask(CreateTaskCommand command) {
        // Verify project exists and user has permission
        Project project = projectRepository.findById(command.projectId())
                .orElseThrow(() -> new IllegalArgumentException("Project not found"));

        // Verify ownership
        if (!project.getOwnerId().equals(command.requesterId())) {
            throw new IllegalArgumentException("Only the project owner can create tasks");
        }

        Task task = Task.create(command.projectId(), command.title());
        return taskRepository.save(task);
    }
}
