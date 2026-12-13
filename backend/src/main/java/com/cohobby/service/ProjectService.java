package com.cohobby.service;

import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.MemberRole;
import com.cohobby.domain.ProgressStage;
import com.cohobby.domain.Project;
import com.cohobby.dto.NewProject;
import com.cohobby.dto.ProjectResponse;
import com.cohobby.error.ConflictException;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.ProjectRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Group projects (FR-3.1 to FR-3.3, UC-05): createProject (US-05), updateProjectProgress (US-06),
 * shareProject and getSharedProjectsFeed (US-07).
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final HobbyGroupRepository groupRepository;

    public ProjectService(ProjectRepository projectRepository, HobbyGroupRepository groupRepository) {
        this.projectRepository = projectRepository;
        this.groupRepository = groupRepository;
    }

    /**
     * Starts a project for a group. Only the group's OWNER may do this. The project starts in
     * PLANNING and is not shared. Unknown group: 404; caller not the OWNER: 403.
     */
    @Transactional
    public ProjectResponse createProject(UUID callerId, NewProject request) {
        HobbyGroup group = groupRepository.findById(request.groupId())
                .orElseThrow(() -> new NotFoundException("Group " + request.groupId() + " does not exist."));
        requireOwner(group, callerId, "Only the Project Owner of this group can create a project.");

        String description = request.description() == null || request.description().isBlank()
                ? null : request.description().strip();
        Project project = new Project(group, request.title().strip(), description);
        return toResponse(projectRepository.saveAndFlush(project));
    }

    /**
     * Advances a project to the next stage (docs/diagrams/uml-seq-progress.md). The project row
     * stays locked until the transaction ends, so two concurrent requests from the same stage
     * cannot both succeed (NFR-R-01). Unknown project: 404; caller not the OWNER: 403; any stage
     * other than the next one (same, skipped, backward, or after COMPLETED): 409.
     */
    @Transactional
    public ProjectResponse updateProgress(UUID callerId, UUID projectId, ProgressStage target) {
        Project project = projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() -> new NotFoundException("Project " + projectId + " does not exist."));
        requireOwner(project.getGroup(), callerId,
                "Only the Project Owner of this group can advance the project progress stage.");

        ProgressStage current = project.getProgressStage();
        if (!current.canAdvanceTo(target)) {
            String detail = current.next()
                    .map(next -> "This project is in " + current + "; it can only advance to " + next
                            + ", not to " + target + ".")
                    .orElse("This project is already COMPLETED; it has no next stage.");
            throw new ConflictException("Stage Skipped or Moved Backward", "STAGE_NOT_SEQUENTIAL", detail);
        }
        project.advanceTo(target);
        return toResponse(projectRepository.saveAndFlush(project));
    }

    /**
     * Publishes a COMPLETED project to the public feed. The row is locked like a stage change, so
     * a share cannot race a concurrent advance. Unknown project: 404; caller not the OWNER: 403;
     * project not COMPLETED: 409. Sharing a project that is already shared returns it unchanged.
     */
    @Transactional
    public ProjectResponse shareProject(UUID callerId, UUID projectId) {
        Project project = projectRepository.findByIdForUpdate(projectId)
                .orElseThrow(() -> new NotFoundException("Project " + projectId + " does not exist."));
        requireOwner(project.getGroup(), callerId, "Only the Project Owner of this group can share the project.");

        if (project.getProgressStage() != ProgressStage.COMPLETED) {
            throw new ConflictException("Project is not COMPLETED", "PROJECT_NOT_COMPLETED",
                    "Finish all milestones before sharing. Current stage: " + project.getProgressStage() + ".");
        }
        project.share();
        return toResponse(projectRepository.saveAndFlush(project));
    }

    /** The public feed: every shared project, the most recently shared first. Empty when none. */
    @Transactional(readOnly = true)
    public List<ProjectResponse> getSharedProjectsFeed() {
        return projectRepository.findSharedFeed().stream().map(ProjectService::toResponse).toList();
    }

    /** 403 unless the caller is the group's OWNER (the owner is a group_member row). */
    static void requireOwner(HobbyGroup group, UUID callerId, String detail) {
        boolean owner = group.getMembers().stream()
                .anyMatch(member -> member.getMemberRole() == MemberRole.OWNER
                        && member.getUserId().equals(callerId));
        if (!owner) {
            throw new ForbiddenException(detail);
        }
    }

    static ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getGroup().getId(),
                project.getTitle(),
                project.getDescription(),
                project.getProgressStage(),
                project.isShared());
    }
}
