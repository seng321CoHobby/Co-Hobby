package com.cohobby.dto;

import java.time.Instant;
import java.util.UUID;

/** Response of POST /dev/token: a signed Bearer JWT for local development only. */
public record DevTokenResponse(String accessToken, String tokenType, UUID userId, Instant expiresAt) {
}
