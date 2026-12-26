package com.cohobby.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** The LoginRequest schema in api/openapi.yaml. */
public record LoginRequest(
        @NotBlank(message = "is required")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String email,

        @NotBlank(message = "is required")
        String password) {

    /** Leaves the password out, so it cannot end up in a log. */
    @Override
    public String toString() {
        return "LoginRequest[email=" + email + "]";
    }
}
