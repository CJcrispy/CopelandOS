package com.copelandos.project.repository;

import com.copelandos.project.entity.ProjectLabel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ProjectLabelRepository extends JpaRepository<ProjectLabel, UUID> {

    Optional<ProjectLabel> findByOwnerIdAndNameIgnoreCase(UUID ownerId, String name);
}
