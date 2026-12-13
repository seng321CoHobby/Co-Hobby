package com.cohobby.controller;

import com.cohobby.dto.AddMemberRequest;
import com.cohobby.dto.GroupListingResponse;
import com.cohobby.dto.NewGroupListing;
import com.cohobby.service.GroupMembershipService;
import com.cohobby.service.GroupService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * listAvailableGroups: GET /api/v1/groups, public. createGroup: POST /api/v1/groups and
 * addGroupMember: POST /api/v1/groups/{groupId}/members, both with a Bearer JWT.
 */
@RestController
public class GroupController {

    private final GroupService groupService;
    private final GroupMembershipService membershipService;

    public GroupController(GroupService groupService, GroupMembershipService membershipService) {
        this.groupService = groupService;
        this.membershipService = membershipService;
    }

    /** A missing category is a 400 (MissingServletRequestParameterException). */
    @GetMapping("/groups")
    public List<GroupListingResponse> listAvailableGroups(@RequestParam String category,
                                                          @RequestParam(required = false) String seekingRole) {
        return groupService.listAvailableGroups(category, seekingRole);
    }

    @PostMapping("/groups")
    public ResponseEntity<GroupListingResponse> createGroup(@AuthenticationPrincipal Jwt jwt,
                                                            @Valid @RequestBody NewGroupListing body) {
        UUID creatorId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.createGroup(creatorId, body));
    }

    @PostMapping("/groups/{groupId}/members")
    public GroupListingResponse addGroupMember(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable UUID groupId,
                                               @Valid @RequestBody AddMemberRequest body) {
        UUID ownerId = UUID.fromString(jwt.getSubject());
        return membershipService.addMember(ownerId, groupId, body);
    }
}
