package com.management.demo.application.port.out;

import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.TaskId;

import java.util.List;
import java.util.Optional;

public interface TaskRepositoryPort {

    Task save(Task task);

    Optional<Task> findById(TaskId taskId);

    List<Task> findByProjectIdAndDeletedFalse(ProjectId projectId);

    boolean existsById(TaskId taskId);
}
