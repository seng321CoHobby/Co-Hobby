package com.cohobby.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** The RegisterRequest schema in api/openapi.yaml. AuthService also limits the password to 72 bytes. */
public record RegisterRequest(
        @NotBlank(message = "is required")
        @Email(message = "must be a valid email address")
        @Size(max = 254, message = "must be at most 254 characters")
        @Pattern(regexp = NewProfile.NO_NUL, message = NewProfile.NUL_MESSAGE)
        String email,

        @NotBlank(message = "is required")
        @Size(min = 8, message = "must be at least 8 characters")
        String password) {

    /** Leaves the password out, so it cannot end up in a log. */
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + "]";
    }
}
