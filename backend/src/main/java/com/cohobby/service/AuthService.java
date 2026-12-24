package com.cohobby.service;

import com.cohobby.domain.User;
import com.cohobby.dto.LoginRequest;
import com.cohobby.dto.RegisterRequest;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ConflictException;
import com.cohobby.error.UnauthorizedException;
import com.cohobby.repository.UserRepository;
import com.cohobby.service.AccessTokenService.AccessToken;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Registration, sign-in, token refresh and sign-out (US-08). */
@Service
public class AuthService {

    /** The access token goes into the response body, the refresh token into the cookie. */
    public record Session(AccessToken accessToken, String refreshToken) {
    }

    /** Unique constraint on users.email (V3__users_and_refresh_tokens.sql). */
    private static final String ONE_ACCOUNT_PER_EMAIL = "uq_users_email";

    /** BCrypt ignores everything after the 72nd byte. */
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;
    private final String unknownUserHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AccessTokenService accessTokenService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessTokenService = accessTokenService;
        this.refreshTokenService = refreshTokenService;
        this.unknownUserHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    /** Creates the account and signs the user in. */
    @Transactional
    public Session register(RegisterRequest request) {
        // Bytes, not characters: letters such as "ş" and "ğ" take two bytes each.
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new BadRequestException("password must be at most " + MAX_PASSWORD_BYTES + " bytes");
        }
        String email = normalize(request.email());
        if (userRepository.existsByEmail(email)) {
            throw emailTaken();
        }
        User user = new User(email, passwordEncoder.encode(request.password()));
        try {
            // Flush now, so that a constraint violation is thrown here and not at commit.
            return newSession(userRepository.saveAndFlush(user).getId());
        } catch (DataIntegrityViolationException ex) {
            // Another request registered this email first, after the check above.
            if (String.valueOf(ex.getMostSpecificCause().getMessage()).contains(ONE_ACCOUNT_PER_EMAIL)) {
                throw emailTaken();
            }
            throw ex;
        }
    }

    /**
     * Checks the password. The answer for an unknown email and a wrong password is the same and
     * takes the same time (a hash is always compared), so it does not reveal who has an account.
     */
    @Transactional
    public Session login(LoginRequest request) {
        Optional<User> user = userRepository.findByEmail(normalize(request.email()));
        String hash = user.map(User::getPasswordHash).orElse(unknownUserHash);
        boolean passwordMatches = passwordEncoder.matches(request.password(), hash);
        if (user.isEmpty() || !passwordMatches) {
            throw new UnauthorizedException("BAD_CREDENTIALS", "The email or password is incorrect.");
        }
        return newSession(user.get().getId());
    }

    /** Not transactional: RefreshTokenService.rotate needs its own rollback rule. */
    public Session refresh(String refreshToken) {
        RefreshTokenService.Rotated rotated = refreshTokenService.rotate(refreshToken);
        return new Session(accessTokenService.issue(rotated.userId()), rotated.token());
    }

    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }

    private Session newSession(UUID userId) {
        return new Session(accessTokenService.issue(userId), refreshTokenService.startFamily(userId));
    }

    /** Locale.ROOT, because a Turkish default locale would turn "I" into "ı". */
    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static ConflictException emailTaken() {
        return new ConflictException("Email Already Registered", "EMAIL_TAKEN",
                "An account with this email already exists.");
    }
}
