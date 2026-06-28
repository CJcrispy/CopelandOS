package com.copelandos.project.dto;

import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.TaskStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjectTaskUpdateRequest(
        @Size(max = 255) String title,
        String description,
        TaskStatus status,
        ProjectPriority priority,
        LocalDate dueDate,
        Boolean completed,
        Integer position
) {
}
