package com.copelandos.project.service;

import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.project.dto.ProjectTaskCreateRequest;
import com.copelandos.project.dto.ProjectTaskResponse;
import com.copelandos.project.dto.ProjectTaskUpdateRequest;
import com.copelandos.project.entity.Project;
import com.copelandos.project.entity.ProjectTask;
import com.copelandos.project.entity.TaskStatus;
import com.copelandos.project.mapper.ProjectMapper;
import com.copelandos.project.repository.ProjectTaskRepository;
import com.copelandos.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectTaskService {

    private final ProjectService projectService;
    private final ProjectTaskRepository projectTaskRepository;
    private final ProjectMapper projectMapper;
    private final OwnedContentAccessHelper accessHelper;

    public ProjectTaskService(
            ProjectService projectService,
            ProjectTaskRepository projectTaskRepository,
            ProjectMapper projectMapper,
            OwnedContentAccessHelper accessHelper
    ) {
        this.projectService = projectService;
        this.projectTaskRepository = projectTaskRepository;
        this.projectMapper = projectMapper;
        this.accessHelper = accessHelper;
    }

    @Transactional(readOnly = true)
    public List<ProjectTaskResponse> listTasks(UUID projectId, UserPrincipal currentUser) {
        Project project = projectService.findProjectOrThrow(projectId);
        accessHelper.assertCanView(currentUser, project, project.getVisibility());

        return projectTaskRepository.findByProjectIdOrderByPositionAsc(projectId).stream()
                .map(projectMapper::toTaskResponse)
                .toList();
    }

    @Transactional
    public ProjectTaskResponse createTask(
            UUID projectId,
            ProjectTaskCreateRequest request,
            UserPrincipal currentUser
    ) {
        Project project = projectService.findProjectOrThrow(projectId);
        accessHelper.assertCanModify(currentUser, project);

        ProjectTask task = new ProjectTask();
        task.setProject(project);
        task.setOwner(project.getOwner());
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        task.setCompleted(Boolean.TRUE.equals(request.completed()));
        task.setPosition(resolvePosition(projectId, request.position()));

        if (task.isCompleted() && task.getStatus() != TaskStatus.DONE) {
            task.setStatus(TaskStatus.DONE);
        }

        return projectMapper.toTaskResponse(projectTaskRepository.save(task));
    }

    @Transactional
    public ProjectTaskResponse updateTask(
            UUID projectId,
            UUID taskId,
            ProjectTaskUpdateRequest request,
            UserPrincipal currentUser
    ) {
        ProjectTask task = findTaskOrThrow(projectId, taskId);
        accessHelper.assertCanModify(currentUser, task.getProject());

        if (request.title() != null) {
            task.setTitle(request.title());
        }
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
        if (request.completed() != null) {
            task.setCompleted(request.completed());
            if (request.completed() && task.getStatus() != TaskStatus.DONE) {
                task.setStatus(TaskStatus.DONE);
            }
        }
        if (request.position() != null) {
            task.setPosition(request.position());
        }

        return projectMapper.toTaskResponse(projectTaskRepository.save(task));
    }

    @Transactional
    public void deleteTask(UUID projectId, UUID taskId, UserPrincipal currentUser) {
        ProjectTask task = findTaskOrThrow(projectId, taskId);
        accessHelper.assertCanModify(currentUser, task.getProject());
        projectTaskRepository.delete(task);
    }

    private ProjectTask findTaskOrThrow(UUID projectId, UUID taskId) {
        return projectTaskRepository.findByIdAndProjectId(taskId, projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private int resolvePosition(UUID projectId, Integer requestedPosition) {
        if (requestedPosition != null) {
            return requestedPosition;
        }
        return projectTaskRepository.countByProjectId(projectId);
    }
}
