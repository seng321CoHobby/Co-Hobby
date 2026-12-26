package com.cohobby.support;

import com.cohobby.config.AuthProperties;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Bearer tokens signed with the application's own key, for tests that go through the real
 * security filter. Three fixed users cover the role checks: the group OWNER, a MEMBER of the same
 * group and an unrelated user. The invalid tokens cover the 401 cases (NFR-S-01).
 *
 * <pre>
 * TestTokens tokens = new TestTokens(jwtEncoder, authProperties);
 * mockMvc.perform(post("/groups").with(tokens.bearer(tokens.owner())) ...);
 * </pre>
 */
public final class TestTokens {

    public static final UUID OWNER_ID = UUID.fromString("0a1b2c3d-0000-4000-8000-00000000000a");
    public static final UUID MEMBER_ID = UUID.fromString("0a1b2c3d-0000-4000-8000-00000000000b");
    public static final UUID STRANGER_ID = UUID.fromString("0a1b2c3d-0000-4000-8000-00000000000c");

    private final JwtEncoder encoder;
    private final AuthProperties properties;

    public TestTokens(JwtEncoder encoder, AuthProperties properties) {
        this.encoder = encoder;
        this.properties = properties;
    }

    public String owner() {
        return forUser(OWNER_ID);
    }

    public String member() {
        return forUser(MEMBER_ID);
    }

    public String stranger() {
        return forUser(STRANGER_ID);
    }

    /** A valid token for this user, good for one hour. */
    public String forUser(UUID userId) {
        Instant now = Instant.now();
        return sign(properties.issuer(), userId.toString(), now, now.plus(Duration.ofHours(1)));
    }

    /** Signed with the right key, but expired well beyond the validator's clock skew. */
    public String expired() {
        Instant now = Instant.now();
        return sign(properties.issuer(), OWNER_ID.toString(), now.minus(Duration.ofHours(2)), now.minus(Duration.ofHours(1)));
    }

    /** Signed with the right key, but issued by someone else. */
    public String wrongIssuer() {
        Instant now = Instant.now();
        return sign("https://not-cohobby.example", OWNER_ID.toString(), now, now.plus(Duration.ofHours(1)));
    }

    /** Signed with the right key, but the {@code sub} claim is not a UUID. */
    public String nonUuidSubject() {
        Instant now = Instant.now();
        return sign(properties.issuer(), "alice", now, now.plus(Duration.ofHours(1)));
    }

    /** Not a JWT at all. */
    public static String malformed() {
        return "not-a-jwt";
    }

    /** Adds {@code Authorization: Bearer <token>} to a MockMvc request. */
    public static RequestPostProcessor bearer(String token) {
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }

    private String sign(String issuer, String subject, Instant issuedAt, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(subject)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
