package com.cohobby.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cohobby.config.AuthProperties;
import com.cohobby.service.AccessTokenService.AccessToken;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class AccessTokenServiceTest {

    private static final AuthProperties PROPERTIES = new AuthProperties("unit-test-secret-with-at-least-32-bytes",
            "cohobby", Duration.ofMinutes(15), Duration.ofDays(7), true, "Strict");
    private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    private static final UUID USER_ID = UUID.randomUUID();

    private final AccessTokenService service = new AccessTokenService(
            new NimbusJwtEncoder(new ImmutableSecret<>(key(PROPERTIES.jwtSecret()))),
            PROPERTIES, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void tokenCarriesTheUserAndTheConfiguredLifetime() {
        AccessToken token = service.issue(USER_ID);

        Jwt jwt = decode(token.value(), PROPERTIES.jwtSecret());
        assertThat(jwt.getSubject()).isEqualTo(USER_ID.toString());
        assertThat(jwt.getClaimAsString("iss")).isEqualTo("cohobby");
        assertThat(jwt.getIssuedAt()).isEqualTo(NOW);
        assertThat(jwt.getExpiresAt()).isEqualTo(NOW.plus(Duration.ofMinutes(15))).isEqualTo(token.expiresAt());
        assertThat(token.userId()).isEqualTo(USER_ID);
    }

    @Test
    void tokenHoldsNothingAboutTheUserButTheId() {
        assertThat(decode(service.issue(USER_ID).value(), PROPERTIES.jwtSecret()).getClaims())
                .containsOnlyKeys("iss", "sub", "iat", "exp");
    }

    @Test
    void tokenDoesNotVerifyWithAnotherKey() {
        String token = service.issue(USER_ID).value();

        assertThatThrownBy(() -> decode(token, "another-secret-that-also-has-32-bytes"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void shortSecretIsRejectedAtStartup() {
        assertThatThrownBy(() -> new AuthProperties("too-short", "cohobby",
                Duration.ofMinutes(15), Duration.ofDays(7), true, "Strict"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("COHOBBY_JWT_SECRET");
    }

    private static Jwt decode(String token, String secret) {
        return NimbusJwtDecoder.withSecretKey(key(secret)).build().decode(token);
    }

    private static SecretKey key(String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }
}
