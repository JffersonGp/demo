package com.management.demo.infrastructure.adapter.out.persistence.repository;

import com.management.demo.infrastructure.adapter.out.persistence.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {

    List<TaskEntity> findByProjectIdAndDeletedFalse(UUID projectId);
}
