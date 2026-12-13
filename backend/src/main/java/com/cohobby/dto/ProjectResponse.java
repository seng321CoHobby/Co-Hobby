package com.cohobby.dto;

import com.cohobby.domain.ProgressStage;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

/**
 * The ProjectResponse schema in api/openapi.yaml. A missing description is left out of the JSON.
 * isShared keeps its "is" prefix in the JSON, as the contract names it.
 */
public record ProjectResponse(
        UUID id,
        UUID groupId,
        String title,
        String description,
        ProgressStage progressStage,
        @JsonProperty("isShared") boolean isShared) {
}
