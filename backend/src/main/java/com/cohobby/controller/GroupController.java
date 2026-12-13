package com.cohobby.controller;

import com.cohobby.dto.GroupListingResponse;
import com.cohobby.dto.NewGroupListing;
import com.cohobby.service.GroupService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** createGroup: POST /api/v1/groups, Bearer JWT. listAvailableGroups (GET) is added by US-03. */
@RestController
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping("/groups")
    public ResponseEntity<GroupListingResponse> createGroup(@AuthenticationPrincipal Jwt jwt,
                                                            @Valid @RequestBody NewGroupListing body) {
        UUID creatorId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.createGroup(creatorId, body));
    }
}
