package com.cohobby.dto;

import java.util.List;
import java.util.UUID;

/** The ProfileResponse schema in api/openapi.yaml. A missing bio is left out of the JSON. */
public record ProfileResponse(
        UUID id,
        UUID userId,
        String displayName,
        String bio,
        String primaryCategory,
        String skillRole,
        List<String> mediaUrls) {
}
