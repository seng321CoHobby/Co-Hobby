package com.cohobby.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.UUID;

/** The AddMemberRequest schema in api/openapi.yaml. A userId that is not a UUID is a 400. */
public record AddMemberRequest(
        @NotNull(message = "is required")
        UUID userId,

        @NotBlank(message = "is required")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String skillRole) {
}
