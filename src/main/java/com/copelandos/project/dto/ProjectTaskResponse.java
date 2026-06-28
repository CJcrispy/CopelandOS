package com.copelandos.project.dto;

import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ProjectTaskResponse(
        UUID id,
        UUID projectId,
        String title,
        String description,
        TaskStatus status,
        ProjectPriority priority,
        LocalDate dueDate,
        boolean completed,
        int position,
        UUID ownerId,
        String ownerUsername,
        Instant createdAt,
        Instant updatedAt
) {
}
