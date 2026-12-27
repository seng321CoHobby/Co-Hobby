package com.cohobby.service;

import com.cohobby.domain.GroupRoleSlot;
import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.JoinRequest;
import com.cohobby.domain.JoinRequestStatus;
import com.cohobby.dto.AddMemberRequest;
import com.cohobby.dto.GroupListingResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ConflictException;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.JoinRequestRepository;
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
    private final JoinRequestRepository joinRequestRepository;

    public GroupMembershipService(HobbyGroupRepository groupRepository, ProfileRepository profileRepository,
                                  JoinRequestRepository joinRequestRepository) {
        this.groupRepository = groupRepository;
        this.profileRepository = profileRepository;
        this.joinRequestRepository = joinRequestRepository;
    }

    /**
     * Adds a user as a MEMBER who fills the open vacancy for the requested skill role. Only the
     * group's OWNER may do this. The group row stays locked until the transaction ends, so two
     * concurrent requests cannot fill the same slot or add the same user twice (NFR-R-01).
     *
     * <p>Checks follow docs/diagrams/uml-seq-add-member.md: unknown group (404), caller not the
     * OWNER (403), invalid role (400), unknown user (404), duplicate member or filled role (409).
     *
     * <p>Pending join requests that this decides are answered in the same transaction (FR-2.7).
     */
    @Transactional
    public GroupListingResponse addMember(UUID callerId, UUID groupId, AddMemberRequest request) {
        HobbyGroup group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new NotFoundException("Group " + groupId + " does not exist."));
        if (!group.isOwnedBy(callerId)) {
            throw new ForbiddenException("Only the Project Owner of this group can add members.");
        }

        String roleName = request.skillRole().strip();
        List<GroupRoleSlot> slots = slotsFor(group, roleName);

        UUID userId = request.userId();
        if (!profileRepository.existsByUserId(userId)) {
            throw new NotFoundException("User " + userId + " does not exist.");
        }
        if (group.hasMember(userId)) {
            throw alreadyMember();
        }
        GroupRoleSlot openSlot = openSlot(slots, roleName);

        group.addMember(userId, openSlot);
        try {
            // Flush now, so that a constraint violation is thrown here and not at commit.
            GroupListingResponse response = GroupService.toResponse(groupRepository.saveAndFlush(group));
            answerJoinRequests(groupId, userId, roleName);
            return response;
        } catch (DataIntegrityViolationException ex) {
            // Safety net behind the lock: the database constraints reject a second membership.
            if (String.valueOf(ex.getMostSpecificCause().getMessage()).contains(ONE_MEMBERSHIP_PER_USER)) {
                throw alreadyMember();
            }
            throw ex;
        }
    }

    /** The group's slots for a needed role; any other role is a 400. */
    static List<GroupRoleSlot> slotsFor(HobbyGroup group, String roleName) {
        List<GroupRoleSlot> slots = group.getRoleSlots().stream()
                .filter(slot -> slot.getSkillRole().getName().equals(roleName))
                .toList();
        if (slots.isEmpty()) {
            throw new BadRequestException("skillRole " + roleName + " is not a needed role of this group.");
        }
        return slots;
    }

    /** The first open slot; a filled role is a 409. */
    static GroupRoleSlot openSlot(List<GroupRoleSlot> slots, String roleName) {
        return slots.stream().filter(GroupRoleSlot::isOpen).findFirst()
                .orElseThrow(() -> new ConflictException("Role Vacancy Full", "ROLE_SLOT_FULL",
                        "The " + roleName + " vacancy has already been filled."));
    }

    /**
     * After a user joined in a role: approves their request for it, and closes the other requests
     * for the same role (it has one slot) and the user's requests for other roles of the group.
     */
    private void answerJoinRequests(UUID groupId, UUID memberId, String roleName) {
        for (JoinRequest request : joinRequestRepository.findByGroupIdAndStatus(groupId, JoinRequestStatus.PENDING)) {
            boolean sameUser = request.getUserId().equals(memberId);
            boolean sameRole = request.getSkillRole().getName().equals(roleName);
            if (sameUser && sameRole) {
                request.answer(JoinRequestStatus.APPROVED);
            } else if (sameUser || sameRole) {
                request.answer(JoinRequestStatus.CLOSED);
            }
        }
    }

    private static ConflictException alreadyMember() {
        return new ConflictException("Already a Member", "ALREADY_MEMBER",
                "This user is already a member of the group.");
    }
}
