package com.management.demo.application.service;

import com.management.demo.application.port.in.GetProjectTasksUseCase;
import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.Task;
import java.util.List;

public class GetProjectTasksService implements GetProjectTasksUseCase {

    private final TaskRepositoryPort taskRepository;

    public GetProjectTasksService(TaskRepositoryPort taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    public List<Task> getProjectTasks(ProjectId projectId) {
        return taskRepository.findByProjectIdAndDeletedFalse(projectId);
    }
}
