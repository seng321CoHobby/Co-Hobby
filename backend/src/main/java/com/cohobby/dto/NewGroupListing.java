package com.cohobby.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * The NewGroupListing schema in api/openapi.yaml. The size limits are those of the database
 * columns; the NUL character is rejected for the same reason as in {@link NewProfile}.
 */
public record NewGroupListing(
        @NotBlank(message = "is required")
        @Size(max = 120, message = "must be at most 120 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String groupName,

        @Size(max = 2000, message = "must be at most 2000 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String description,

        @NotBlank(message = "is required")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String category,

        @NotBlank(message = "is required")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String creatorSkillRole,

        @NotEmpty(message = "must contain at least one role")
        List<@NotBlank(message = "must not be blank")
             @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE) String> neededRoles) {
}
