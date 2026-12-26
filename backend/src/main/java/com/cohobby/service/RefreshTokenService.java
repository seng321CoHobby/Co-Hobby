package com.cohobby.service;

import com.cohobby.config.AuthProperties;
import com.cohobby.domain.RefreshToken;
import com.cohobby.error.UnauthorizedException;
import com.cohobby.repository.RefreshTokenRepository;
import com.cohobby.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Rotating refresh tokens (US-08). Each token works once: a refresh revokes it and creates the next
 * one of the same family. A token that comes back after that was copied, so the whole family is
 * revoked and the user has to sign in again. The only exception is a token that was replaced a moment
 * ago, see {@link #REUSE_GRACE}.
 */
@Service
public class RefreshTokenService {

    /** The next refresh token and the user it belongs to. */
    public record Rotated(UUID userId, String token) {
    }

    /**
     * A browser that reloads the page during a refresh never receives the next cookie and sends the
     * old one again. Within this time that is a repeated request, not a stolen token. It is longer
     * than the 10 seconds after which the web app gives up on a refresh.
     */
    static final Duration REUSE_GRACE = Duration.ofSeconds(30);

    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final AuthProperties properties;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository,
                               AuthProperties properties, Clock clock) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
        this.properties = properties;
        this.clock = clock;
    }

    /** Creates the first token of a new sign-in. */
    @Transactional
    public String startFamily(UUID userId) {
        return create(userId, UUID.randomUUID());
    }

    /**
     * Exchanges a token for the next one of its family. Without {@code noRollbackFor}, the 401 for
     * a reused token would also roll back the revocation of its family.
     */
    @Transactional(noRollbackFor = UnauthorizedException.class)
    public Rotated rotate(String token) {
        RefreshToken current = findLocked(token).orElseThrow(RefreshTokenService::invalidToken);
        Instant now = clock.instant();
        if (current.isRevoked()) {
            // Always revokes the token that replaced this one, so a family never has two that work.
            // If there was none, the sign-in had already ended (sign-out or a reused token).
            boolean signedIn = refreshTokenRepository.revokeFamily(current.getFamilyId(), now) > 0;
            if (!signedIn || !current.isRevokedAfter(now.minus(REUSE_GRACE))) {
                throw invalidToken();
            }
        } else if (current.isExpired(now)) {
            throw invalidToken();
        } else {
            current.revoke(now);
        }
        return new Rotated(current.getUserId(), create(current.getUserId(), current.getFamilyId()));
    }

    /** Ends the sign-in this token belongs to. An unknown token is ignored: it is signed out already. */
    @Transactional
    public void revoke(String token) {
        findLocked(token).ifPresent(current ->
                refreshTokenRepository.revokeFamily(current.getFamilyId(), clock.instant()));
    }

    /**
     * Locks the user before reading the token. Two requests with the same token then run one after
     * the other, and revoking a family cannot miss a token that another request is just creating.
     */
    private Optional<RefreshToken> findLocked(String token) {
        String hash = sha256(token);
        return refreshTokenRepository.findUserIdByTokenHash(hash)
                .flatMap(userRepository::lockById)
                .flatMap(user -> refreshTokenRepository.findByTokenHash(hash));
    }

    private String create(UUID userId, UUID familyId) {
        byte[] bytes = new byte[TOKEN_BYTES];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        Instant expiresAt = clock.instant().plus(properties.refreshTtl());
        refreshTokenRepository.save(new RefreshToken(userId, familyId, sha256(token), expiresAt));
        return token;
    }

    /** A fast hash is enough: unlike a password, 256 random bits cannot be guessed. */
    static String sha256(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Every Java runtime has SHA-256", ex);
        }
    }

    /** The same answer for an unknown, expired and reused token. */
    private static UnauthorizedException invalidToken() {
        return new UnauthorizedException("INVALID_REFRESH_TOKEN",
                "The refresh token is missing, expired or already used. Sign in again.");
    }
}
