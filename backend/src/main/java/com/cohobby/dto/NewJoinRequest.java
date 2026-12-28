package com.cohobby.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The NewJoinRequest schema in api/openapi.yaml. */
public record NewJoinRequest(
        @NotBlank(message = "is required")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String skillRole,

        @Size(max = 500, message = "must be at most 500 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String message) {
}
