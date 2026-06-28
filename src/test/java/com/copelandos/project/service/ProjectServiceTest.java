package com.copelandos.project.service;

import com.copelandos.common.exception.ResourceNotFoundException;
import com.copelandos.common.service.OwnedContentAccessHelper;
import com.copelandos.project.dto.ProjectCreateRequest;
import com.copelandos.project.dto.ProjectResponse;
import com.copelandos.project.dto.ProjectUpdateRequest;
import com.copelandos.project.entity.Project;
import com.copelandos.project.entity.ProjectCategory;
import com.copelandos.project.entity.ProjectPriority;
import com.copelandos.project.entity.ProjectStatus;
import com.copelandos.project.mapper.ProjectMapper;
import com.copelandos.project.repository.ProjectRepository;
import com.copelandos.common.enums.Visibility;
import com.copelandos.security.UserPrincipal;
import com.copelandos.users.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectMapper projectMapper;

    @Mock
    private OwnedContentAccessHelper accessHelper;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void createSetsOwnerAndDefaults() {
        UUID userId = UUID.randomUUID();
        UserPrincipal principal = org.mockito.Mockito.mock(UserPrincipal.class);

        User owner = new User();
        owner.setUsername("chris");
        when(accessHelper.resolveOwner(principal)).thenReturn(owner);

        Project saved = new Project();
        saved.setTitle("Home Server");
        saved.setStatus(ProjectStatus.IDEA);
        saved.setPriority(ProjectPriority.MEDIUM);
        saved.setCategory(ProjectCategory.OTHER);
        saved.setVisibility(Visibility.PRIVATE);
        saved.setOwner(owner);
        when(projectRepository.save(any(Project.class))).thenReturn(saved);
        when(projectMapper.toResponse(saved)).thenReturn(
                new ProjectResponse(
                        UUID.randomUUID(),
                        saved.getTitle(),
                        null,
                        saved.getStatus(),
                        saved.getPriority(),
                        saved.getCategory(),
                        null,
                        null,
                        null,
                        null,
                        false,
                        saved.getVisibility(),
                        java.util.List.of(),
                        userId,
                        owner.getUsername(),
                        null,
                        null
                )
        );

        ProjectResponse response = projectService.create(new ProjectCreateRequest("Home Server"), principal);

        assertThat(response.title()).isEqualTo("Home Server");
        assertThat(response.status()).isEqualTo(ProjectStatus.IDEA);
        assertThat(response.priority()).isEqualTo(ProjectPriority.MEDIUM);
        assertThat(response.category()).isEqualTo(ProjectCategory.OTHER);
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    void updateRejectsDueDateBeforeStartDate() {
        UUID projectId = UUID.randomUUID();
        Project project = new Project();
        project.setStartDate(java.time.LocalDate.of(2026, 6, 1));
        project.setDueDate(java.time.LocalDate.of(2026, 6, 15));
        UserPrincipal principal = org.mockito.Mockito.mock(UserPrincipal.class);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> projectService.update(
                projectId,
                new ProjectUpdateRequest(null, null, null, null, null, null,
                        java.time.LocalDate.of(2026, 5, 1), null, null, null, null),
                principal
        )).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Due date cannot be before start date");
    }

    @Test
    void updateDeniesNonOwner() {
        UUID projectId = UUID.randomUUID();
        Project project = new Project();
        UserPrincipal principal = org.mockito.Mockito.mock(UserPrincipal.class);

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        doThrow(new AccessDeniedException("denied"))
                .when(accessHelper).assertCanModify(principal, project);

        assertThatThrownBy(() -> projectService.update(projectId, new ProjectUpdateRequest(
                "Updated", null, null, null, null, null, null, null, null, null, null
        ), principal))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void getByIdThrowsWhenNotFound() {
        UUID projectId = UUID.randomUUID();
        when(projectRepository.findById(projectId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getById(projectId, null))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
