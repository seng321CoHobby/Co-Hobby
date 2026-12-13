package com.cohobby.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.ProgressStage;
import com.cohobby.domain.Project;
import com.cohobby.domain.SkillRole;
import com.cohobby.domain.TagCategory;
import com.cohobby.dto.NewProject;
import com.cohobby.dto.ProjectResponse;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.ProjectRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    private static final UUID OWNER_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
    private static final UUID OTHER_USER_ID = UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7");
    private static final UUID GROUP_ID = UUID.fromString("b3c2a1d0-1111-4c3b-9a5e-0123456789ab");

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private HobbyGroupRepository groupRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void newProjectStartsInPlanningAndIsNotShared() {
        groupExists();
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(call -> call.getArgument(0));

        ProjectResponse response = projectService.createProject(OWNER_ID,
                new NewProject(GROUP_ID, "  First EP Recording ", " Four tracks in two weeks. "));

        ArgumentCaptor<Project> saved = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getProgressStage()).isEqualTo(ProgressStage.PLANNING);
        assertThat(saved.getValue().isShared()).isFalse();
        assertThat(saved.getValue().getSharedAt()).isNull();

        assertThat(response.title()).isEqualTo("First EP Recording");
        assertThat(response.description()).isEqualTo("Four tracks in two weeks.");
        assertThat(response.progressStage()).isEqualTo(ProgressStage.PLANNING);
        assertThat(response.isShared()).isFalse();
    }

    @Test
    void blankDescriptionIsStoredAsEmpty() {
        groupExists();
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(call -> call.getArgument(0));

        ProjectResponse response = projectService.createProject(OWNER_ID, new NewProject(GROUP_ID, "EP", "  "));

        assertThat(response.description()).isNull();
    }

    @Test
    void callerWhoIsNotTheOwnerGets403() {
        groupExists();

        assertThatThrownBy(() -> projectService.createProject(OTHER_USER_ID, new NewProject(GROUP_ID, "EP", null)))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Only the Project Owner of this group can create a project.");
        verify(projectRepository, never()).saveAndFlush(any());
    }

    @Test
    void unknownGroupGets404() {
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.createProject(OWNER_ID, new NewProject(GROUP_ID, "EP", null)))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Group " + GROUP_ID + " does not exist.");
        verify(projectRepository, never()).saveAndFlush(any());
    }

    private void groupExists() {
        TagCategory music = new TagCategory("Music");
        HobbyGroup group = new HobbyGroup("Ankara Indie Collective", null, music);
        group.addOwner(OWNER_ID, new SkillRole(music, "Guitarist"));
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.of(group));
    }
}
