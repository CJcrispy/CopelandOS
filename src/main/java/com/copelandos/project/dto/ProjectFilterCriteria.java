package com.copelandos.project.dto;

import com.copelandos.project.entity.ProjectCategory;
import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.ProjectStatus;

import java.util.UUID;

public record ProjectFilterCriteria(
        ProjectStatus status,
        ProjectPriority priority,
        ProjectCategory category,
        Boolean favorite,
        String title,
        UUID ownerId
) {
}
