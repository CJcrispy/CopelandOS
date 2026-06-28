package com.copelandos.project.mapper;

import com.copelandos.project.dto.ProjectResponse;
import com.copelandos.project.dto.ProjectTaskResponse;
import com.copelandos.project.entity.Project;
import com.copelandos.project.entity.ProjectLabel;
import com.copelandos.project.entity.ProjectTask;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        List<String> labels = project.getLabels().stream()
                .map(ProjectLabel::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();

        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                project.getStatus(),
                project.getPriority(),
                project.getCategory(),
                project.getStartDate(),
                project.getDueDate(),
                project.getCompletedDate(),
                project.getCoverImage(),
                project.isFavorite(),
                project.getVisibility(),
                labels,
                project.getOwner().getId(),
                project.getOwner().getUsername(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }

    public ProjectTaskResponse toTaskResponse(ProjectTask task) {
        return new ProjectTaskResponse(
                task.getId(),
                task.getProject().getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.isCompleted(),
                task.getPosition(),
                task.getOwner().getId(),
                task.getOwner().getUsername(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}
