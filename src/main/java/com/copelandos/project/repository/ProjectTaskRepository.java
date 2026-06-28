package com.copelandos.project.repository;

import com.copelandos.project.entity.ProjectTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectTaskRepository extends JpaRepository<ProjectTask, UUID> {

    List<ProjectTask> findByProjectIdOrderByPositionAsc(UUID projectId);

    Optional<ProjectTask> findByIdAndProjectId(UUID id, UUID projectId);

    int countByProjectId(UUID projectId);
}
