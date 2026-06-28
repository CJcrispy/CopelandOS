package com.copelandos.project.controller;

import com.copelandos.common.dto.ApiResponse;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.project.dto.ProjectCreateRequest;
import com.copelandos.project.dto.ProjectFilterCriteria;
import com.copelandos.project.dto.ProjectResponse;
import com.copelandos.project.dto.ProjectUpdateRequest;
import com.copelandos.project.entity.ProjectCategory;
import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.ProjectStatus;
import com.copelandos.project.service.ProjectService;
import com.copelandos.security.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProjectResponse>>> list(
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) ProjectPriority priority,
            @RequestParam(required = false) ProjectCategory category,
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) UUID ownerId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        ProjectFilterCriteria criteria = new ProjectFilterCriteria(
                status, priority, category, favorite, title, ownerId
        );
        return ResponseEntity.ok(ApiResponse.ok(projectService.list(principal, criteria, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectResponse>> getById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok(projectService.getById(id, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProjectCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(projectService.create(request, principal)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectResponse>> update(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ProjectUpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok(projectService.update(id, request, principal)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        projectService.delete(id, principal);
        return ResponseEntity.noContent().build();
    }
}
