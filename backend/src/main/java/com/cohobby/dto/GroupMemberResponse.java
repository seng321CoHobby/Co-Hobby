package com.cohobby.dto;

import com.cohobby.domain.MemberRole;
import java.util.UUID;

/** The GroupMember schema in api/openapi.yaml. */
public record GroupMemberResponse(UUID userId, MemberRole memberRole, String skillRole) {
}
