package com.cohobby.service;

import com.cohobby.config.DemoSignIn;
import com.cohobby.dto.DevTokenResponse;
import com.cohobby.error.ForbiddenException;
import com.cohobby.repository.UserRepository;
import com.cohobby.service.AccessTokenService.AccessToken;
import java.time.Duration;
import java.util.UUID;
import org.springframework.stereotype.Service;

/** Issues tokens without a password for the demo sign-in, but never for a registered account. */
@Service
@DemoSignIn
public class DevTokenService {

    /** Longer than a normal access token, because the demo sign-in has no refresh token. */
    static final Duration TTL = Duration.ofHours(8);

    private final AccessTokenService accessTokenService;
    private final UserRepository userRepository;

    public DevTokenService(AccessTokenService accessTokenService, UserRepository userRepository) {
        this.accessTokenService = accessTokenService;
        this.userRepository = userRepository;
    }

    /**
     * Issues a token whose {@code sub} is the given user ID, or a new random one when it is null.
     * The seeded demo users have no account, so they work; a registered user needs the password.
     */
    public DevTokenResponse issueToken(UUID requestedUserId) {
        if (requestedUserId != null && userRepository.existsById(requestedUserId)) {
            throw new ForbiddenException("This user has an account. Sign in with its email and password.");
        }
        UUID userId = requestedUserId != null ? requestedUserId : UUID.randomUUID();
        AccessToken token = accessTokenService.issue(userId, TTL);
        return new DevTokenResponse(token.value(), "Bearer", userId, token.expiresAt());
    }
}
