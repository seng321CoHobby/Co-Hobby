package com.cohobby.dto;

import java.time.Instant;
import java.util.UUID;

/** Response of POST /dev/token: a signed Bearer JWT for the demo sign-in and tests only. */
public record DevTokenResponse(String accessToken, String tokenType, UUID userId, Instant expiresAt) {
}
