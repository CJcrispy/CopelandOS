package com.copelandos.project.service;

import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.project.dto.ProjectLabelCreateRequest;
import com.copelandos.project.dto.ProjectLabelResponse;
import com.copelandos.project.entity.Project;
import com.copelandos.project.entity.ProjectLabel;
import com.copelandos.project.repository.ProjectLabelRepository;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProjectLabelService {

    private final ProjectService projectService;
    private final ProjectLabelRepository projectLabelRepository;
    private final OwnedContentAccessHelper accessHelper;

    public ProjectLabelService(
            ProjectService projectService,
            ProjectLabelRepository projectLabelRepository,
            OwnedContentAccessHelper accessHelper
    ) {
        this.projectService = projectService;
        this.projectLabelRepository = projectLabelRepository;
        this.accessHelper = accessHelper;
    }

    @Transactional
    public ProjectLabelResponse addLabel(
            UUID projectId,
            ProjectLabelCreateRequest request,
            UserPrincipal currentUser
    ) {
        Project project = projectService.findProjectOrThrow(projectId);
        accessHelper.assertCanModify(currentUser, project);

        ProjectLabel label = resolveLabel(project.getOwner(), request.name().trim());
        project.getLabels().add(label);

        return toResponse(label);
    }

    @Transactional
    public void removeLabel(UUID projectId, UUID labelId, UserPrincipal currentUser) {
        Project project = projectService.findProjectOrThrow(projectId);
        accessHelper.assertCanModify(currentUser, project);

        ProjectLabel label = projectLabelRepository.findById(labelId)
                .orElseThrow(() -> new ResourceNotFoundException("Label not found"));

        if (!project.getLabels().remove(label)) {
            throw new ResourceNotFoundException("Label not found on this project");
        }
    }

    private ProjectLabel resolveLabel(User owner, String name) {
        return projectLabelRepository
                .findByOwnerIdAndNameIgnoreCase(owner.getId(), name)
                .orElseGet(() -> {
                    ProjectLabel created = new ProjectLabel();
                    created.setName(name);
                    created.setOwner(owner);
                    return projectLabelRepository.save(created);
                });
    }

    private ProjectLabelResponse toResponse(ProjectLabel label) {
        return new ProjectLabelResponse(label.getId(), label.getName());
    }
}
