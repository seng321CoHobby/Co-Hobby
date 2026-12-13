package com.cohobby.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;

/**
 * The NewProject schema in api/openapi.yaml. The size limits are those of the database columns;
 * the NUL character is rejected for the same reason as in {@link NewProfile}.
 */
public record NewProject(
        @NotNull(message = "is required")
        UUID groupId,

        @NotBlank(message = "is required")
        @Size(max = 160, message = "must be at most 160 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String title,

        @Size(max = 2000, message = "must be at most 2000 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String description) {
}
