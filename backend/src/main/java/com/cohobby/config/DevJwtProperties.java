package com.cohobby.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings of the local JWT stub (dev profile only).
 *
 * @param secret HMAC-SHA256 key, at least 32 bytes; override with COHOBBY_DEV_JWT_SECRET
 * @param issuer value of the {@code iss} claim, checked when tokens are decoded
 * @param ttl    lifetime of issued tokens
 */
@ConfigurationProperties(prefix = "cohobby.dev-jwt")
public record DevJwtProperties(String secret, String issuer, Duration ttl) {

    public DevJwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("cohobby.dev-jwt.secret must be at least 32 bytes for HS256");
        }
        if (issuer == null || issuer.isBlank()) {
            issuer = "cohobby-dev-stub";
        }
        if (ttl == null) {
            ttl = Duration.ofHours(8);
        }
    }
}
