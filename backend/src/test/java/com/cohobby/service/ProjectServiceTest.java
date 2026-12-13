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
import com.cohobby.error.ConflictException;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.ProjectRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    private static final UUID OWNER_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
    private static final UUID OTHER_USER_ID = UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7");
    private static final UUID GROUP_ID = UUID.fromString("b3c2a1d0-1111-4c3b-9a5e-0123456789ab");
    private static final UUID PROJECT_ID = UUID.fromString("9b2f6c1e-2222-4d3c-8a7b-0123456789cd");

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

    @ParameterizedTest
    @CsvSource({"PLANNING, WEEK_1", "WEEK_1, WEEK_2", "WEEK_2, COMPLETED"})
    void ownerAdvancesToTheNextStage(ProgressStage current, ProgressStage next) {
        Project project = projectIn(current);
        when(projectRepository.saveAndFlush(project)).thenReturn(project);

        ProjectResponse response = projectService.updateProgress(OWNER_ID, PROJECT_ID, next);

        assertThat(response.progressStage()).isEqualTo(next);
        assertThat(project.getProgressStage()).isEqualTo(next);
        assertThat(response.isShared()).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"PLANNING, WEEK_2", "PLANNING, COMPLETED", "PLANNING, PLANNING", "WEEK_2, WEEK_1", "WEEK_1, PLANNING"})
    void skippedSameOrBackwardStageGets409(ProgressStage current, ProgressStage target) {
        Project project = projectIn(current);

        assertThatThrownBy(() -> projectService.updateProgress(OWNER_ID, PROJECT_ID, target))
                .isInstanceOf(ConflictException.class)
                .hasMessage("This project is in " + current + "; it can only advance to "
                        + current.next().orElseThrow() + ", not to " + target + ".")
                .extracting("code").isEqualTo("STAGE_NOT_SEQUENTIAL");
        assertThat(project.getProgressStage()).isEqualTo(current);
        verify(projectRepository, never()).saveAndFlush(any());
    }

    @Test
    void completedProjectCannotAdvance() {
        projectIn(ProgressStage.COMPLETED);

        assertThatThrownBy(() -> projectService.updateProgress(OWNER_ID, PROJECT_ID, ProgressStage.WEEK_1))
                .isInstanceOf(ConflictException.class)
                .hasMessage("This project is already COMPLETED; it has no next stage.");
        verify(projectRepository, never()).saveAndFlush(any());
    }

    @Test
    void callerWhoIsNotTheOwnerCannotAdvance() {
        Project project = projectIn(ProgressStage.PLANNING);

        assertThatThrownBy(() -> projectService.updateProgress(OTHER_USER_ID, PROJECT_ID, ProgressStage.WEEK_1))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Only the Project Owner of this group can advance the project progress stage.");
        assertThat(project.getProgressStage()).isEqualTo(ProgressStage.PLANNING);
        verify(projectRepository, never()).saveAndFlush(any());
    }

    @Test
    void unknownProjectGets404() {
        when(projectRepository.findByIdForUpdate(PROJECT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.updateProgress(OWNER_ID, PROJECT_ID, ProgressStage.WEEK_1))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Project " + PROJECT_ID + " does not exist.");
    }

    // ---- shareProject and getSharedProjectsFeed (US-07) ----

    @Test
    void ownerSharesACompletedProject() {
        Project project = projectIn(ProgressStage.COMPLETED);
        when(projectRepository.saveAndFlush(project)).thenReturn(project);

        ProjectResponse response = projectService.shareProject(OWNER_ID, PROJECT_ID);

        assertThat(response.isShared()).isTrue();
        assertThat(response.progressStage()).isEqualTo(ProgressStage.COMPLETED);
        assertThat(project.isShared()).isTrue();
        assertThat(project.getSharedAt()).isNotNull();
    }

    @Test
    void sharingAgainKeepsTheFirstSharedTime() {
        Project project = projectIn(ProgressStage.COMPLETED);
        when(projectRepository.saveAndFlush(project)).thenReturn(project);
        projectService.shareProject(OWNER_ID, PROJECT_ID);
        Instant firstSharedAt = project.getSharedAt();

        ProjectResponse response = projectService.shareProject(OWNER_ID, PROJECT_ID);

        assertThat(response.isShared()).isTrue();
        assertThat(project.getSharedAt()).isEqualTo(firstSharedAt);
    }

    @ParameterizedTest
    @EnumSource(value = ProgressStage.class, names = {"PLANNING", "WEEK_1", "WEEK_2"})
    void projectThatIsNotCompletedGets409(ProgressStage stage) {
        Project project = projectIn(stage);

        assertThatThrownBy(() -> projectService.shareProject(OWNER_ID, PROJECT_ID))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Finish all milestones before sharing. Current stage: " + stage + ".")
                .extracting("code").isEqualTo("PROJECT_NOT_COMPLETED");
        assertThat(project.isShared()).isFalse();
        assertThat(project.getSharedAt()).isNull();
        verify(projectRepository, never()).saveAndFlush(any());
    }

    @Test
    void callerWhoIsNotTheOwnerCannotShare() {
        Project project = projectIn(ProgressStage.COMPLETED);

        assertThatThrownBy(() -> projectService.shareProject(OTHER_USER_ID, PROJECT_ID))
                .isInstanceOf(ForbiddenException.class)
                .hasMessage("Only the Project Owner of this group can share the project.");
        assertThat(project.isShared()).isFalse();
        verify(projectRepository, never()).saveAndFlush(any());
    }

    @Test
    void sharingAnUnknownProjectGets404() {
        when(projectRepository.findByIdForUpdate(PROJECT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.shareProject(OWNER_ID, PROJECT_ID))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Project " + PROJECT_ID + " does not exist.");
    }

    @Test
    void feedListsSharedProjectsInTheRepositoryOrder() {
        Project newer = sharedProject("Son Vapur");
        Project older = sharedProject("First EP Recording");
        when(projectRepository.findSharedFeed()).thenReturn(List.of(newer, older));

        List<ProjectResponse> feed = projectService.getSharedProjectsFeed();

        assertThat(feed).extracting(ProjectResponse::title).containsExactly("Son Vapur", "First EP Recording");
        assertThat(feed).allSatisfy(item -> {
            assertThat(item.isShared()).isTrue();
            assertThat(item.progressStage()).isEqualTo(ProgressStage.COMPLETED);
        });
    }

    @Test
    void feedIsEmptyWhenNothingIsShared() {
        when(projectRepository.findSharedFeed()).thenReturn(List.of());

        assertThat(projectService.getSharedProjectsFeed()).isEmpty();
    }

    /** A COMPLETED and shared project of an owned group. */
    private static Project sharedProject(String title) {
        Project project = new Project(ownedGroup(), title, null);
        for (ProgressStage step = ProgressStage.PLANNING; step != ProgressStage.COMPLETED;
                step = step.next().orElseThrow()) {
            project.advanceTo(step.next().orElseThrow());
        }
        project.share();
        return project;
    }

    /** A project of an owned group, already moved to the given stage, returned by the locking lookup. */
    private Project projectIn(ProgressStage stage) {
        Project project = new Project(ownedGroup(), "First EP Recording", null);
        for (ProgressStage step = ProgressStage.PLANNING; step != stage; step = step.next().orElseThrow()) {
            project.advanceTo(step.next().orElseThrow());
        }
        when(projectRepository.findByIdForUpdate(PROJECT_ID)).thenReturn(Optional.of(project));
        return project;
    }

    private void groupExists() {
        when(groupRepository.findById(GROUP_ID)).thenReturn(Optional.of(ownedGroup()));
    }

    private static HobbyGroup ownedGroup() {
        TagCategory music = new TagCategory("Music");
        HobbyGroup group = new HobbyGroup("Ankara Indie Collective", null, music);
        group.addOwner(OWNER_ID, new SkillRole(music, "Guitarist"));
        return group;
    }
}
