package com.management.demo.application.port.in;

import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.Task;

import java.util.List;

public interface GetProjectTasksUseCase {
    List<Task> getProjectTasks(ProjectId projectId);
}
