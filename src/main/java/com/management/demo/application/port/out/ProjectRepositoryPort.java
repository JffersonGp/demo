package com.management.demo.application.port.out;

import com.management.demo.domain.model.Project;
import com.management.demo.domain.model.ProjectId;
import com.management.demo.domain.model.UserId;

import java.util.List;
import java.util.Optional;

public interface ProjectRepositoryPort {

    Project save(Project project);

    Optional<Project> findById(ProjectId projectId);

    List<Project> findByOwnerIdAndDeletedFalse(UserId ownerId);

    boolean existsById(ProjectId projectId);
}
