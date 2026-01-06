package com.management.demo.application.service;

import com.management.demo.application.port.in.DeleteTaskUseCase;
import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.ProjectId;

public class DeleteTaskService implements DeleteTaskUseCase {

    private final TaskRepositoryPort taskRepository;
    private final ProjectRepositoryPort projectRepository;

    public DeleteTaskService(TaskRepositoryPort taskRepository, ProjectRepositoryPort projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    public void deleteTask(DeleteTaskCommand command) {
        Task task = taskRepository.findById(command.taskId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!taskRepository.existsById(command.taskId())) {
            throw new RuntimeException("Task not found");
        }

        // Ensure user belongs to the project owner or similar authorization if needed.
        // For now trusting the command. Ideally we check if project.owner == userId.
        var project = projectRepository.findById(task.getProjectId())
                .orElseThrow(() -> new RuntimeException("Project not found"));

        if (!project.getOwnerId().equals(command.userId())) {
            throw new RuntimeException("Not authorized to delete task in this project");
        }

        task.softDelete();
        taskRepository.save(task);
    }
}
