package com.copelandos.project.service;

import com.copelandos.common.audit.AuditService;
import com.copelandos.common.dto.PageResponse;
import com.copelandos.common.enums.Visibility;
import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.project.dto.ProjectCreateRequest;
import com.copelandos.project.dto.ProjectFilterCriteria;
import com.copelandos.project.dto.ProjectResponse;
import com.copelandos.project.dto.ProjectUpdateRequest;
import com.copelandos.project.entity.Project;
import com.copelandos.project.entity.ProjectCategory;
import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.ProjectStatus;
import com.copelandos.project.mapper.ProjectMapper;
import com.copelandos.project.repository.ProjectRepository;
import com.copelandos.project.specification.ProjectSpecification;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;
    private final OwnedContentAccessHelper accessHelper;
    private final AuditService auditService;

    public ProjectService(
            ProjectRepository projectRepository,
            ProjectMapper projectMapper,
            OwnedContentAccessHelper accessHelper,
            AuditService auditService
    ) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
        this.accessHelper = accessHelper;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> list(
            UserPrincipal currentUser,
            ProjectFilterCriteria criteria,
            Pageable pageable
    ) {
        Page<Project> page = projectRepository.findAll(
                ProjectSpecification.withFilters(currentUser, criteria),
                pageable
        );
        return PageResponse.from(page.map(projectMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ProjectResponse getById(UUID id, UserPrincipal currentUser) {
        Project project = findProjectOrThrow(id);
        accessHelper.assertCanView(currentUser, project, project.getVisibility());
        return projectMapper.toResponse(project);
    }

    @Transactional
    public ProjectResponse create(ProjectCreateRequest request, UserPrincipal currentUser) {
        User owner = accessHelper.resolveOwner(currentUser);

        Project project = new Project();
        project.setTitle(request.title());
        project.setStatus(ProjectStatus.IDEA);
        project.setPriority(ProjectPriority.MEDIUM);
        project.setCategory(ProjectCategory.OTHER);
        project.setFavorite(false);
        project.setVisibility(Visibility.PRIVATE);
        project.setOwner(owner);

        Project saved = projectRepository.save(project);
        auditService.projectCreated(owner.getId(), saved.getId(), saved.getTitle());
        return projectMapper.toResponse(saved);
    }

    @Transactional
    public ProjectResponse update(UUID id, ProjectUpdateRequest request, UserPrincipal currentUser) {
        Project project = findProjectOrThrow(id);
        accessHelper.assertCanModify(currentUser, project);

        if (request.title() != null) {
            project.setTitle(request.title());
        }
        if (request.description() != null) {
            project.setDescription(request.description());
        }
        if (request.status() != null) {
            project.setStatus(request.status());
        }
        if (request.priority() != null) {
            project.setPriority(request.priority());
        }
        if (request.category() != null) {
            project.setCategory(request.category());
        }
        if (request.startDate() != null) {
            project.setStartDate(request.startDate());
        }
        if (request.dueDate() != null) {
            project.setDueDate(request.dueDate());
        }
        if (request.completedDate() != null) {
            project.setCompletedDate(request.completedDate());
        }
        if (request.coverImage() != null) {
            project.setCoverImage(request.coverImage());
        }
        if (request.favorite() != null) {
            project.setFavorite(request.favorite());
        }
        if (request.visibility() != null) {
            project.setVisibility(request.visibility());
        }

        assertValidDates(project.getStartDate(), project.getDueDate());

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional
    public void delete(UUID id, UserPrincipal currentUser) {
        Project project = findProjectOrThrow(id);
        accessHelper.assertCanModify(currentUser, project);
        projectRepository.delete(project);
    }

    Project findProjectOrThrow(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private void assertValidDates(LocalDate startDate, LocalDate dueDate) {
        if (startDate != null && dueDate != null && dueDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Due date cannot be before start date");
        }
    }
}

