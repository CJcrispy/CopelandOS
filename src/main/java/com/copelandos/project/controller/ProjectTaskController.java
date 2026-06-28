package com.copelandos.project.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.project.dto.ProjectTaskCreateRequest;
import com.copelandos.project.dto.ProjectTaskResponse;
import com.copelandos.project.dto.ProjectTaskUpdateRequest;
import com.copelandos.project.service.ProjectTaskService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class ProjectTaskController {

    private final ProjectTaskService projectTaskService;

    public ProjectTaskController(ProjectTaskService projectTaskService) {
        this.projectTaskService = projectTaskService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProjectTaskResponse>>> list(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(projectTaskService.listTasks(projectId, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectTaskResponse>> create(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProjectTaskCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(projectTaskService.createTask(projectId, request, principal)));
    }

    @PatchMapping("/{taskId}")
    public ResponseEntity<ApiResponse<ProjectTaskResponse>> update(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProjectTaskUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                projectTaskService.updateTask(projectId, taskId, request, principal)));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        projectTaskService.deleteTask(projectId, taskId, principal);
        return ResponseEntity.noContent().build();
    }
}
