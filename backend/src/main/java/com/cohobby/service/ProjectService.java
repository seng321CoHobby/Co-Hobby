package com.cohobby.service;

import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.MemberRole;
import com.cohobby.domain.Project;
import com.cohobby.dto.NewProject;
import com.cohobby.dto.ProjectResponse;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.ProjectRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Group projects (FR-3.1, UC-05): createProject (US-05). */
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
