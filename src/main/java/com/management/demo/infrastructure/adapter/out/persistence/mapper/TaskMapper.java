package com.management.demo.infrastructure.adapter.out.persistence.mapper;

import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.Task;
import com.management.demo.domain.model.TaskId;
import com.management.demo.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public Task toDomain(TaskEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Task(
            TaskId.of(entity.getId()),
            ProjectId.of(entity.getProjectId()),
            entity.getTitle(),
            entity.getCompleted(),
            entity.getDeleted()
        );
    }

    public TaskEntity toEntity(Task domain) {
        if (domain == null) {
            return null;
        }

        TaskEntity entity = new TaskEntity();
        entity.setId(domain.getId().value());
        entity.setProjectId(domain.getProjectId().value());
        entity.setTitle(domain.getTitle());
        entity.setCompleted(domain.isCompleted());
        entity.setDeleted(domain.isDeleted());

        return entity;
    }
}
