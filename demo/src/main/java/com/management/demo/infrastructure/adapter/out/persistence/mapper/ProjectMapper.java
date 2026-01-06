package com.management.demo.infrastructure.adapter.out.persistence.mapper;

import com.management.demo.domain.model.*;
import com.management.demo.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public Project toDomain(ProjectEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Project(
            ProjectId.of(entity.getId()),
            UserId.of(entity.getOwnerId()),
            entity.getName(),
            mapToDomainStatus(entity.getStatus()),
            entity.getDeleted()
        );
    }

    public ProjectEntity toEntity(Project domain) {
        if (domain == null) {
            return null;
        }

        ProjectEntity entity = new ProjectEntity();
        entity.setId(domain.getId().value());
        entity.setOwnerId(domain.getOwnerId().value());
        entity.setName(domain.getName());
        entity.setStatus(mapToEntityStatus(domain.getStatus()));
        entity.setDeleted(domain.isDeleted());

        return entity;
    }

    private ProjectStatus mapToDomainStatus(ProjectEntity.ProjectStatus entityStatus) {
        return switch (entityStatus) {
            case DRAFT -> ProjectStatus.DRAFT;
            case ACTIVE -> ProjectStatus.ACTIVE;
        };
    }

    private ProjectEntity.ProjectStatus mapToEntityStatus(ProjectStatus domainStatus) {
        return switch (domainStatus) {
            case DRAFT -> ProjectEntity.ProjectStatus.DRAFT;
            case ACTIVE -> ProjectEntity.ProjectStatus.ACTIVE;
        };
    }
}
