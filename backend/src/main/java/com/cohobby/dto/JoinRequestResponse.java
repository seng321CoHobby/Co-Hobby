package com.cohobby.dto;

import com.cohobby.domain.JoinRequestStatus;
import java.time.Instant;
import java.util.UUID;

/** The JoinRequest schema in api/openapi.yaml. A missing message or answeredAt is left out of the JSON. */
public record JoinRequestResponse(
        UUID id,
        UUID groupId,
        String groupName,
        String category,
        String skillRole,
        String message,
        JoinRequestStatus status,
        Instant createdAt,
        Instant answeredAt,
        boolean unread,
        ProfileResponse requester) {
}
