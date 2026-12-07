package com.cohobby.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * The NewProfile schema in api/openapi.yaml. The size limits are those of the database columns.
 * PostgreSQL cannot store the NUL character in text, so it is rejected here with a 400.
 */
public record NewProfile(
        @NotBlank(message = "is required")
        @Size(max = 100, message = "must be at most 100 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String displayName,

        @Size(max = 1000, message = "must be at most 1000 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String bio,

        @NotBlank(message = "is required")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String primaryCategory,

        @NotBlank(message = "is required")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String skillRole,

        List<@NotNull(message = "must not be null")
             @Size(max = 2048, message = "must be at most 2048 characters")
             @HttpUrl String> mediaUrls) {

    static final String NO_NUL = "[^\\x00]*";
    static final String NUL_MESSAGE = "must not contain the NUL character";
}
