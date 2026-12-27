package com.cohobby.service;

import com.cohobby.domain.GroupRoleSlot;
import com.cohobby.domain.HobbyGroup;
import com.cohobby.domain.JoinRequest;
import com.cohobby.domain.JoinRequestStatus;
import com.cohobby.domain.Profile;
import com.cohobby.dto.AddMemberRequest;
import com.cohobby.dto.JoinRequestResponse;
import com.cohobby.dto.JoinRequestSummaryResponse;
import com.cohobby.dto.NewJoinRequest;
import com.cohobby.error.ConflictException;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.repository.HobbyGroupRepository;
import com.cohobby.repository.JoinRequestRepository;
import com.cohobby.repository.ProfileRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Join requests (UC-07): a hobbyist asks for an open role (FR-2.4, FR-2.5) and the group's owner
 * answers (FR-2.6). Every change takes the lock on the group row first, like
 * {@link GroupMembershipService}, so a request cannot be answered twice or slip in while its role is
 * being filled.
 */
@Service
public class JoinRequestService {

    private final JoinRequestRepository requestRepository;
    private final HobbyGroupRepository groupRepository;
    private final ProfileRepository profileRepository;
    private final GroupMembershipService membershipService;

    public JoinRequestService(JoinRequestRepository requestRepository, HobbyGroupRepository groupRepository,
                              ProfileRepository profileRepository, GroupMembershipService membershipService) {
        this.requestRepository = requestRepository;
        this.groupRepository = groupRepository;
        this.profileRepository = profileRepository;
        this.membershipService = membershipService;
    }

    /** Stores a pending request of the caller for an open role (requestToJoin). */
    @Transactional
    public JoinRequestResponse requestToJoin(UUID callerId, UUID groupId, NewJoinRequest body) {
        HobbyGroup group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new NotFoundException("Group " + groupId + " does not exist."));
        String roleName = body.skillRole().strip();
        List<GroupRoleSlot> slots = GroupMembershipService.slotsFor(group, roleName);

        Profile profile = profileRepository.findByUserId(callerId)
                .orElseThrow(() -> new ConflictException("Profile Required", "PROFILE_REQUIRED",
                        "Create your profile first. The owner decides with it."));
        if (group.hasMember(callerId)) {
            throw new ConflictException("Already a Member", "ALREADY_MEMBER",
                    "You are already a member of this group.");
        }
        GroupRoleSlot openSlot = GroupMembershipService.openSlot(slots, roleName);
        boolean alreadyPending = requestRepository.findByGroupIdAndStatus(groupId, JoinRequestStatus.PENDING).stream()
                .anyMatch(other -> other.getUserId().equals(callerId)
                        && other.getSkillRole().getName().equals(roleName));
        if (alreadyPending) {
            throw new ConflictException("Request Already Sent", "REQUEST_PENDING",
                    "You already asked for the " + roleName + " role. The owner has not answered yet.");
        }

        String message = body.message() == null || body.message().isBlank() ? null : body.message().strip();
        JoinRequest request = requestRepository.saveAndFlush(
                new JoinRequest(group, callerId, openSlot.getSkillRole(), message));
        return toResponse(request, profile);
    }

    /** The pending requests for all groups the caller owns (listReceivedJoinRequests). */
    @Transactional(readOnly = true)
    public List<JoinRequestResponse> listReceived(UUID ownerId) {
        return toResponses(requestRepository.findPendingForOwner(ownerId));
    }

    /** The caller's own requests with their answers (listSentJoinRequests). */
    @Transactional(readOnly = true)
    public List<JoinRequestResponse> listSent(UUID callerId) {
        return toResponses(requestRepository.findSentBy(callerId));
    }

    /** What is new for the caller, for the number in the top bar (getJoinRequestSummary). */
    @Transactional(readOnly = true)
    public JoinRequestSummaryResponse summary(UUID callerId) {
        return new JoinRequestSummaryResponse(
                requestRepository.countPendingForOwner(callerId), requestRepository.countUnreadAnswers(callerId));
    }

    @Transactional
    public void markAnswersRead(UUID callerId) {
        requestRepository.markAnswersRead(callerId, Instant.now());
    }

    /**
     * Adds the requester to the role. addMember also marks this request as approved and closes the
     * ones that can no longer succeed, in the same transaction.
     */
    @Transactional
    public JoinRequestResponse approve(UUID callerId, UUID requestId) {
        JoinRequest request = pendingRequestForOwner(callerId, requestId);
        membershipService.addMember(callerId, request.getGroup().getId(),
                new AddMemberRequest(request.getUserId(), request.getSkillRole().getName()));
        return toResponses(List.of(request)).getFirst();
    }

    @Transactional
    public JoinRequestResponse deny(UUID callerId, UUID requestId) {
        JoinRequest request = pendingRequestForOwner(callerId, requestId);
        request.answer(JoinRequestStatus.DENIED);
        return toResponses(List.of(request)).getFirst();
    }

    /** The request, read after its group is locked, so that its status is final or still pending for us. */
    private JoinRequest pendingRequestForOwner(UUID callerId, UUID requestId) {
        HobbyGroup group = requestRepository.findGroupIdById(requestId)
                .flatMap(groupRepository::findByIdForUpdate)
                .orElseThrow(() -> new NotFoundException("Join request " + requestId + " does not exist."));
        if (!group.isOwnedBy(callerId)) {
            throw new ForbiddenException("Only the Project Owner of this group can answer the request.");
        }
        JoinRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new NotFoundException("Join request " + requestId + " does not exist."));
        if (!request.isPending()) {
            throw new ConflictException("Request Already Answered", "REQUEST_ANSWERED",
                    "This request is no longer pending.");
        }
        return request;
    }

    private List<JoinRequestResponse> toResponses(List<JoinRequest> requests) {
        List<UUID> userIds = requests.stream().map(JoinRequest::getUserId).distinct().toList();
        // Every requester has a profile: requestToJoin asks for one, and profiles are never deleted.
        Map<UUID, Profile> profiles = profileRepository.findByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(Profile::getUserId, Function.identity()));
        return requests.stream().map(request -> toResponse(request, profiles.get(request.getUserId()))).toList();
    }

    private static JoinRequestResponse toResponse(JoinRequest request, Profile profile) {
        HobbyGroup group = request.getGroup();
        return new JoinRequestResponse(
                request.getId(),
                group.getId(),
                group.getName(),
                group.getCategory().getName(),
                request.getSkillRole().getName(),
                request.getMessage(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getAnsweredAt(),
                request.isUnread(),
                ProfileService.toResponse(profile));
    }
}
