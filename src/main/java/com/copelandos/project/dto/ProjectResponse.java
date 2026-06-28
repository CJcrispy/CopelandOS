package com.copelandos.project.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.project.entity.ProjectCategory;
import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.ProjectStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ProjectResponse(
        UUID id,
        String title,
        String description,
        ProjectStatus status,
        ProjectPriority priority,
        ProjectCategory category,
        LocalDate startDate,
        LocalDate dueDate,
        LocalDate completedDate,
        String coverImage,
        boolean favorite,
        Visibility visibility,
        List<String> labels,
        UUID ownerId,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt
) {
}
