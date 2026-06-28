package com.copelandos.project.dto;

import com.copelandos.common.enums.Visibility;
import com.copelandos.project.entity.ProjectCategory;
import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.ProjectStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjectUpdateRequest(
        @Size(max = 255) String title,
        String description,
        ProjectStatus status,
        ProjectPriority priority,
        ProjectCategory category,
        LocalDate startDate,
        LocalDate dueDate,
        LocalDate completedDate,
        @Size(max = 2048) String coverImage,
        Boolean favorite,
        Visibility visibility
) {
}
