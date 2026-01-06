package com.management.demo.infrastructure.adapter.out.persistence;

import com.management.demo.application.port.out.ProjectRepositoryPort;
import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.UserId;
import com.management.demo.infrastructure.adapter.out.persistence.entity.ProjectEntity;
import com.management.demo.infrastructure.adapter.out.persistence.mapper.ProjectMapper;
import com.management.demo.infrastructure.adapter.out.persistence.repository.ProjectJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ProjectRepositoryAdapter implements ProjectRepositoryPort {

    private final ProjectJpaRepository projectJpaRepository;
    private final ProjectMapper projectMapper;

    public ProjectRepositoryAdapter(ProjectJpaRepository projectJpaRepository,
                                   ProjectMapper projectMapper) {
        this.projectJpaRepository = projectJpaRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public Project save(Project project) {
        ProjectEntity entity = projectMapper.toEntity(project);
        ProjectEntity saved = projectJpaRepository.save(entity);
        return projectMapper.toDomain(saved);
    }

    @Override
    public Optional<Project> findById(ProjectId projectId) {
        return projectJpaRepository.findById(projectId.value())
                .map(projectMapper::toDomain);
    }

    @Override
    public List<Project> findByOwnerIdAndDeletedFalse(UserId ownerId) {
        List<ProjectEntity> entities = projectJpaRepository.findByOwnerIdAndDeletedFalse(ownerId.value());
        return entities.stream()
                .map(projectMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(ProjectId projectId) {
        return projectJpaRepository.existsById(projectId.value());
    }
}
