package com.cohobby.dto;

import com.cohobby.domain.ProgressStage;
import jakarta.validation.constraints.NotNull;

/** The ProgressUpdateRequest schema in api/openapi.yaml. An unknown stage name is a 400 MALFORMED_BODY. */
public record ProgressUpdateRequest(
        @NotNull(message = "is required")
        ProgressStage progressStage) {
}
