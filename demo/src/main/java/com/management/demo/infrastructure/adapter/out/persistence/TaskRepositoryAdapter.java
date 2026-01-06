package com.management.demo.infrastructure.adapter.out.persistence;

import com.management.demo.application.port.out.TaskRepositoryPort;
import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.TaskId;
import com.management.demo.infrastructure.adapter.out.persistence.entity.TaskEntity;
import com.management.demo.infrastructure.adapter.out.persistence.mapper.TaskMapper;
import com.management.demo.infrastructure.adapter.out.persistence.repository.TaskJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final TaskJpaRepository taskJpaRepository;
    private final TaskMapper taskMapper;

    public TaskRepositoryAdapter(TaskJpaRepository taskJpaRepository,
                                TaskMapper taskMapper) {
        this.taskJpaRepository = taskJpaRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public Task save(Task task) {
        TaskEntity entity = taskMapper.toEntity(task);
        TaskEntity saved = taskJpaRepository.save(entity);
        return taskMapper.toDomain(saved);
    }

    @Override
    public Optional<Task> findById(TaskId taskId) {
        return taskJpaRepository.findById(taskId.value())
                .map(taskMapper::toDomain);
    }

    @Override
    public List<Task> findByProjectIdAndDeletedFalse(ProjectId projectId) {
        List<TaskEntity> entities = taskJpaRepository.findByProjectIdAndDeletedFalse(projectId.value());
        return entities.stream()
                .map(taskMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(TaskId taskId) {
        return taskJpaRepository.existsById(taskId.value());
    }
}
