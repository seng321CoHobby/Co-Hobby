package com.cohobby.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cohobby.config.AuthProperties;
import com.cohobby.domain.RefreshToken;
import com.cohobby.domain.User;
import com.cohobby.error.UnauthorizedException;
import com.cohobby.repository.RefreshTokenRepository;
import com.cohobby.repository.UserRepository;
import com.cohobby.service.RefreshTokenService.Rotated;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/** Issuing, rotation and revocation of refresh tokens, with a fixed clock and mocked repositories. */
class RefreshTokenServiceTest {

    private static final AuthProperties PROPERTIES = new AuthProperties("unit-test-secret-with-at-least-32-bytes",
            "cohobby", Duration.ofMinutes(15), Duration.ofDays(7), true, "Strict");
    private static final Instant NOW = Instant.parse("2026-12-22T12:00:00Z");
    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID FAMILY_ID = UUID.randomUUID();

    private final RefreshTokenRepository tokens = mock(RefreshTokenRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final RefreshTokenService service =
            new RefreshTokenService(tokens, users, PROPERTIES, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void onlyTheHashOfANewTokenIsStored() {
        String token = service.startFamily(USER_ID);

        RefreshToken stored = saved();
        assertThat(token).hasSize(43); // 32 bytes in Base64 without padding
        assertThat(stored.getTokenHash()).hasSize(64).isNotEqualTo(token)
                .isEqualTo(RefreshTokenService.sha256(token));
        assertThat(stored.getUserId()).isEqualTo(USER_ID);
        assertThat(stored.getExpiresAt()).isEqualTo(NOW.plus(Duration.ofDays(7)));
        assertThat(stored.isRevoked()).isFalse();
    }

    @Test
    void everySignInGetsItsOwnTokenAndFamily() {
        String first = service.startFamily(USER_ID);
        String second = service.startFamily(USER_ID);

        ArgumentCaptor<RefreshToken> stored = ArgumentCaptor.forClass(RefreshToken.class);
        verify(tokens, times(2)).save(stored.capture());
        assertThat(first).isNotEqualTo(second);
        assertThat(stored.getAllValues()).extracting(RefreshToken::getFamilyId).doesNotHaveDuplicates();
    }

    @Test
    void rotationRevokesTheOldTokenAndKeepsTheFamily() {
        RefreshToken current = existing("current", NOW.plusSeconds(1));

        Rotated rotated = service.rotate("current");

        assertThat(current.isRevoked()).isTrue();
        assertThat(rotated.userId()).isEqualTo(USER_ID);
        assertThat(rotated.token()).isNotEqualTo("current");
        assertThat(saved().getFamilyId()).isEqualTo(FAMILY_ID);
        verify(tokens, never()).revokeFamily(any(), any());
    }

    @Test
    void reuseOfARevokedTokenRevokesTheFamily() {
        existing("used", NOW.plusSeconds(60)).revoke(NOW.minusSeconds(60));

        assertInvalid("used");

        verify(tokens).revokeFamily(FAMILY_ID, NOW);
        verify(tokens, never()).save(any());
    }

    @Test
    void aTokenReplacedAMomentAgoStillGetsTheNextOne() {
        existing("replaced", NOW.plusSeconds(60)).revoke(NOW.minusSeconds(29));
        when(tokens.revokeFamily(FAMILY_ID, NOW)).thenReturn(1);

        Rotated rotated = service.rotate("replaced");

        // The token that never arrived is revoked, so only the new one works.
        verify(tokens).revokeFamily(FAMILY_ID, NOW);
        assertThat(rotated.userId()).isEqualTo(USER_ID);
        assertThat(saved().getTokenHash()).isEqualTo(RefreshTokenService.sha256(rotated.token()));
        assertThat(saved().getFamilyId()).isEqualTo(FAMILY_ID);
    }

    @Test
    void aReplacedTokenIsRejectedOnceTheGraceTimeIsOver() {
        existing("replaced", NOW.plusSeconds(60)).revoke(NOW.minus(RefreshTokenService.REUSE_GRACE));
        when(tokens.revokeFamily(FAMILY_ID, NOW)).thenReturn(1);

        assertInvalid("replaced");

        verify(tokens).revokeFamily(FAMILY_ID, NOW);
        verify(tokens, never()).save(any());
    }

    @Test
    void aTokenRevokedBySigningOutGetsNoGraceTime() {
        existing("signed-out", NOW.plusSeconds(60)).revoke(NOW.minusSeconds(1));
        when(tokens.revokeFamily(FAMILY_ID, NOW)).thenReturn(0);

        assertInvalid("signed-out");

        verify(tokens, never()).save(any());
    }

    @Test
    void expiredTokenIsRejectedFromItsExactExpiry() {
        existing("expired", NOW);

        assertInvalid("expired");

        verify(tokens, never()).save(any());
        verify(tokens, never()).revokeFamily(any(), any());
    }

    @Test
    void unknownTokenIsRejected() {
        assertInvalid("unknown");
    }

    @Test
    void signOutRevokesTheFamily() {
        existing("current", NOW.plusSeconds(60));

        service.revoke("current");

        verify(tokens).revokeFamily(FAMILY_ID, NOW);
    }

    @Test
    void signOutWithAnUnknownTokenIsIgnored() {
        service.revoke("unknown");

        verify(tokens, never()).revokeFamily(any(), any());
    }

    private void assertInvalid(String token) {
        assertThatThrownBy(() -> service.rotate(token))
                .isInstanceOfSatisfying(UnauthorizedException.class,
                        ex -> assertThat(ex.getCode()).isEqualTo("INVALID_REFRESH_TOKEN"));
    }

    private RefreshToken existing(String token, Instant expiresAt) {
        String hash = RefreshTokenService.sha256(token);
        RefreshToken stored = new RefreshToken(USER_ID, FAMILY_ID, hash, expiresAt);
        when(tokens.findUserIdByTokenHash(hash)).thenReturn(Optional.of(USER_ID));
        when(users.lockById(USER_ID)).thenReturn(Optional.of(new User("ada@example.com", "hash")));
        when(tokens.findByTokenHash(hash)).thenReturn(Optional.of(stored));
        return stored;
    }

    private RefreshToken saved() {
        ArgumentCaptor<RefreshToken> stored = ArgumentCaptor.forClass(RefreshToken.class);
        verify(tokens).save(stored.capture());
        return stored.getValue();
    }
}
