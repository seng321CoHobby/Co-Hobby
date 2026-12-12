package com.cohobby.service;

import com.cohobby.domain.GroupRoleSlot;
import com.cohobby.domain.HobbyGroup;
import com.cohobby.dto.AddMemberRequest;
import com.cohobby.dto.GroupListingResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ConflictException;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.ProfileRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Member assignment to open roles (FR-2.3, US-04, addGroupMember). */
@Service
public class GroupMembershipService {

    /** Unique constraint on group_member (group_id, user_id) in V1__initial_schema.sql. */
    private static final String ONE_MEMBERSHIP_PER_USER = "uq_group_member_user";

    private final HobbyGroupRepository groupRepository;
    private final ProfileRepository profileRepository;

    public GroupMembershipService(HobbyGroupRepository groupRepository, ProfileRepository profileRepository) {
        this.groupRepository = groupRepository;
        this.profileRepository = profileRepository;
    }

    /**
     * Adds a user as a MEMBER who fills the open vacancy for the requested skill role. Only the
     * group's OWNER may do this. The group row stays locked until the transaction ends, so two
     * concurrent requests cannot fill the same slot or add the same user twice (NFR-R-01).
     *
     * <p>Checks follow docs/diagrams/uml-seq-add-member.md: unknown group (404), caller not the
     * OWNER (403), invalid role (400), unknown user (404), duplicate member or filled role (409).
     */
    @Transactional
    public GroupListingResponse addMember(UUID callerId, UUID groupId, AddMemberRequest request) {
        HobbyGroup group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new NotFoundException("Group " + groupId + " does not exist."));
        if (!group.isOwnedBy(callerId)) {
            throw new ForbiddenException("Only the Project Owner of this group can add members.");
        }

        String roleName = request.skillRole().strip();
        List<GroupRoleSlot> slots = group.getRoleSlots().stream()
                .filter(slot -> slot.getSkillRole().getName().equals(roleName))
                .toList();
        if (slots.isEmpty()) {
            throw new BadRequestException("skillRole " + roleName + " is not a needed role of this group.");
        }

        UUID userId = request.userId();
        if (!profileRepository.existsByUserId(userId)) {
            throw new NotFoundException("User " + userId + " does not exist.");
        }
        if (group.hasMember(userId)) {
            throw alreadyMember();
        }
        GroupRoleSlot openSlot = slots.stream().filter(GroupRoleSlot::isOpen).findFirst()
                .orElseThrow(() -> new ConflictException("Role Vacancy Full", "ROLE_SLOT_FULL",
                        "The " + roleName + " vacancy has already been filled."));

        group.addMember(userId, openSlot);
        try {
            // Flush now, so that a constraint violation is thrown here and not at commit.
            return GroupService.toResponse(groupRepository.saveAndFlush(group));
        } catch (DataIntegrityViolationException ex) {
            // Safety net behind the lock: the database constraints reject a second membership.
            if (String.valueOf(ex.getMostSpecificCause().getMessage()).contains(ONE_MEMBERSHIP_PER_USER)) {
                throw alreadyMember();
            }
            throw ex;
        }
    }

    private static ConflictException alreadyMember() {
        return new ConflictException("Already a Member", "ALREADY_MEMBER",
                "This user is already a member of the group.");
    }
}
