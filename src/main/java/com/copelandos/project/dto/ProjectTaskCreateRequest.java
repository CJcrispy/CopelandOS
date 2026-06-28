package com.copelandos.project.dto;

import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjectTaskCreateRequest(
        @NotBlank @Size(max = 255) String title,
        String description,
        @NotNull TaskStatus status,
        @NotNull ProjectPriority priority,
        LocalDate dueDate,
        Boolean completed,
        Integer position
) {
}
