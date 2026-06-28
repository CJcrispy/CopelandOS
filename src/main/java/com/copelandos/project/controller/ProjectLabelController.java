package com.copelandos.project.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.project.dto.ProjectLabelCreateRequest;
import com.copelandos.project.dto.ProjectLabelResponse;
import com.copelandos.project.service.ProjectLabelService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/labels")
public class ProjectLabelController {

    private final ProjectLabelService projectLabelService;

    public ProjectLabelController(ProjectLabelService projectLabelService) {
        this.projectLabelService = projectLabelService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectLabelResponse>> addLabel(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProjectLabelCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(projectLabelService.addLabel(projectId, request, principal)));
    }

    @DeleteMapping("/{labelId}")
    public ResponseEntity<Void> removeLabel(
            @PathVariable UUID projectId,
            @PathVariable UUID labelId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        projectLabelService.removeLabel(projectId, labelId, principal);
        return ResponseEntity.noContent().build();
    }
}
