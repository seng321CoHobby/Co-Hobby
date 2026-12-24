package com.cohobby.dto;

import java.time.Instant;
import java.util.UUID;

/** The AuthResponse schema in api/openapi.yaml. The refresh token is only in the cookie. */
public record AuthResponse(String accessToken, String tokenType, UUID userId, Instant expiresAt) {
}
