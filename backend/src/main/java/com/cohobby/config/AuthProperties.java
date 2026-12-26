package com.cohobby.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Settings of the access and refresh tokens (DD-03).
 *
 * @param jwtSecret      HMAC-SHA256 key, at least 32 bytes; set with COHOBBY_JWT_SECRET
 * @param issuer         value of the {@code iss} claim, checked when tokens are decoded
 * @param accessTtl      lifetime of access tokens
 * @param refreshTtl     lifetime of refresh tokens and their cookie
 * @param cookieSecure   sends the refresh cookie over HTTPS only
 * @param cookieSameSite SameSite attribute of the refresh cookie
 */
@ConfigurationProperties(prefix = "cohobby.auth")
public record AuthProperties(String jwtSecret, String issuer, Duration accessTtl, Duration refreshTtl,
                             boolean cookieSecure, String cookieSameSite) {

    public AuthProperties {
        // HS256 needs a 256-bit key: stop at startup instead of running with a weak one.
        if (jwtSecret == null || jwtSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("COHOBBY_JWT_SECRET must be at least 32 bytes for HS256");
        }
    }
}
