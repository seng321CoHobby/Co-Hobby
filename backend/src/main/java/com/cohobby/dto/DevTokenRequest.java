package com.cohobby.dto;

import java.util.UUID;

/** Optional body of POST /dev/token. A random user ID is used when userId is missing. */
public record DevTokenRequest(UUID userId) {
}
