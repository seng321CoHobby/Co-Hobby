package com.cohobby.controller;

import com.cohobby.config.AuthProperties;
import com.cohobby.dto.AuthResponse;
import com.cohobby.dto.LoginRequest;
import com.cohobby.dto.RegisterRequest;
import com.cohobby.error.UnauthorizedException;
import com.cohobby.service.AccessTokenService.AccessToken;
import com.cohobby.service.AuthService;
import com.cohobby.service.AuthService.Session;
import jakarta.validation.Valid;
import java.time.Duration;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * register, login, refresh and logout (US-08). The access token is in the response body; the
 * refresh token is only in an httpOnly cookie, so JavaScript in the browser cannot read it.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    static final String REFRESH_COOKIE = "cohobby_refresh";

    /** The full path as the browser sees it, so the cookie is not sent with other API calls. */
    private static final String COOKIE_PATH = "/api/v1/auth";

    private final AuthService authService;
    private final AuthProperties properties;

    public AuthController(AuthService authService, AuthProperties properties) {
        this.authService = authService;
        this.properties = properties;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return signedIn(HttpStatus.CREATED, authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return signedIn(HttpStatus.OK, authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken == null) {
            throw new UnauthorizedException("INVALID_REFRESH_TOKEN",
                    "The refresh token is missing, expired or already used. Sign in again.");
        }
        return signedIn(HttpStatus.OK, authService.refresh(refreshToken));
    }

    /** Always 204, also without a cookie, so signing out twice is not an error. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken != null) {
            authService.logout(refreshToken);
        }
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshCookie("", Duration.ZERO).toString())
                .build();
    }

    private ResponseEntity<AuthResponse> signedIn(HttpStatus status, Session session) {
        AccessToken accessToken = session.accessToken();
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE,
                        refreshCookie(session.refreshToken(), properties.refreshTtl()).toString())
                .cacheControl(CacheControl.noStore())
                .body(new AuthResponse(
                        accessToken.value(), "Bearer", accessToken.userId(), accessToken.expiresAt()));
    }

    /** A max age of zero makes the browser delete the cookie. */
    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(properties.cookieSecure())
                .sameSite(properties.cookieSameSite())
                .path(COOKIE_PATH)
                .maxAge(maxAge)
                .build();
    }
}
