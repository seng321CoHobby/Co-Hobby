package com.cohobby.dto;

import java.util.List;
import java.util.UUID;

/**
 * The GroupListingResponse schema in api/openapi.yaml. neededRoles lists the roles that are still
 * open, in the order getTags returns them. A missing description is left out of the JSON.
 */
public record GroupListingResponse(
        UUID id,
        String groupName,
        String description,
        String category,
        String creatorSkillRole,
        List<String> neededRoles,
        List<GroupMemberResponse> members) {
}
