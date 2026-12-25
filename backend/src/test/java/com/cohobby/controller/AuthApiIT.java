package com.cohobby.controller;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.support.PostgresIntegrationTest;
import com.cohobby.support.TestTokens;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** US-08 end to end against a real PostgreSQL: register, login, refresh and logout. */
class AuthApiIT extends PostgresIntegrationTest {

    private static final String COOKIE = AuthController.REFRESH_COOKIE;
    private static final String PASSWORD = "correct horse battery";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private String email;

    @BeforeEach
    void pickAnUnusedEmail() {
        email = UUID.randomUUID() + "@example.com";
    }

    @AfterEach
    void deleteTheAccount() {
        jdbc.update("DELETE FROM profile WHERE user_id IN (SELECT id FROM users WHERE email = ?)", email);
        jdbc.update("DELETE FROM users WHERE email = ?", email);
    }

    @Test
    void registerLoginRefreshLogout() throws Exception {
        String userId = JsonPath.read(register().andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.userId");

        MockHttpServletResponse login = login(email, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse();
        createProfile(JsonPath.read(login.getContentAsString(), "$.accessToken"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId));

        MockHttpServletResponse refreshed = refresh(login.getCookie(COOKIE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(userId))
                .andReturn().getResponse();
        // 400 and not 401: the new access token is accepted, and the profile exists already.
        createProfile(JsonPath.read(refreshed.getContentAsString(), "$.accessToken"))
                .andExpect(status().isBadRequest())
                .andExpect(problem("PROFILE_EXISTS"));

        send("/auth/logout", null, refreshed.getCookie(COOKIE))
                .andExpect(status().isNoContent())
                .andExpect(cookie().value(COOKIE, ""))
                .andExpect(cookie().maxAge(COOKIE, 0));
        refresh(refreshed.getCookie(COOKIE))
                .andExpect(status().isUnauthorized())
                .andExpect(problem("INVALID_REFRESH_TOKEN"));
    }

    @Test
    void refreshTokenIsOnlyInAProtectedCookie() throws Exception {
        MockHttpServletResponse response = register()
                .andExpect(header().string("Set-Cookie", allOf(
                        containsString("HttpOnly"), containsString("Secure"), containsString("SameSite=Strict"),
                        containsString("Path=/api/v1/auth"), containsString("Max-Age=604800"))))
                .andExpect(header().string("Cache-Control", "no-store"))
                .andReturn().getResponse();

        assertThat(response.getContentAsString()).doesNotContain(response.getCookie(COOKIE).getValue());
    }

    @Test
    void passwordAndRefreshTokenAreStoredAsHashes() throws Exception {
        String token = register().andReturn().getResponse().getCookie(COOKIE).getValue();

        assertThat(jdbc.queryForObject("SELECT password_hash FROM users WHERE email = ?", String.class, email))
                .startsWith("$2").doesNotContain(PASSWORD);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM refresh_tokens WHERE token_hash = ?",
                Integer.class, token)).isZero();
    }

    @Test
    void reuseOfARefreshTokenEndsTheSession() throws Exception {
        Cookie first = register().andReturn().getResponse().getCookie(COOKIE);
        Cookie second = refresh(first).andExpect(status().isOk()).andReturn().getResponse().getCookie(COOKIE);
        letTheGraceTimePass();

        refresh(first).andExpect(status().isUnauthorized()).andExpect(problem("INVALID_REFRESH_TOKEN"));

        // The newest token of the family no longer works either.
        refresh(second).andExpect(status().isUnauthorized()).andExpect(problem("INVALID_REFRESH_TOKEN"));
    }

    /** A page reload during a refresh: the server answered, but the browser never got the new cookie. */
    @Test
    void refreshIsRepeatedWhenTheAnswerGotLost() throws Exception {
        Cookie first = register().andReturn().getResponse().getCookie(COOKIE);
        Cookie lost = refresh(first).andExpect(status().isOk()).andReturn().getResponse().getCookie(COOKIE);

        Cookie received = refresh(first).andExpect(status().isOk()).andReturn().getResponse().getCookie(COOKIE);

        assertThat(usableTokens()).isOne();
        letTheGraceTimePass();
        refresh(received).andExpect(status().isOk());
        // Whoever holds the lost one ends the session by using it.
        refresh(lost).andExpect(status().isUnauthorized()).andExpect(problem("INVALID_REFRESH_TOKEN"));
        assertThat(usableTokens()).isZero();
    }

    @Test
    void aReplacedTokenDoesNotWorkAfterLogout() throws Exception {
        Cookie first = register().andReturn().getResponse().getCookie(COOKIE);
        Cookie second = refresh(first).andReturn().getResponse().getCookie(COOKIE);
        send("/auth/logout", null, second).andExpect(status().isNoContent());

        refresh(first).andExpect(status().isUnauthorized()).andExpect(problem("INVALID_REFRESH_TOKEN"));
        refresh(second).andExpect(status().isUnauthorized()).andExpect(problem("INVALID_REFRESH_TOKEN"));
        assertThat(usableTokens()).isZero();
    }

    @Test
    void endingOneSessionLeavesOtherDevicesSignedIn() throws Exception {
        Cookie laptop = register().andReturn().getResponse().getCookie(COOKIE);
        Cookie phone = login(email, PASSWORD).andReturn().getResponse().getCookie(COOKIE);

        send("/auth/logout", null, laptop).andExpect(status().isNoContent());

        refresh(phone).andExpect(status().isOk());
    }

    @Test
    void expiredRefreshTokenIsRejected() throws Exception {
        Cookie cookie = register().andReturn().getResponse().getCookie(COOKIE);
        jdbc.update("UPDATE refresh_tokens SET expires_at = now() - interval '1 second' "
                + "WHERE user_id = (SELECT id FROM users WHERE email = ?)", email);

        refresh(cookie).andExpect(status().isUnauthorized()).andExpect(problem("INVALID_REFRESH_TOKEN"));
    }

    @Test
    void refreshWorksWhileAnInvalidAccessTokenIsInTheHeader() throws Exception {
        Cookie cookie = register().andReturn().getResponse().getCookie(COOKIE);

        mockMvc.perform(post("/auth/refresh").cookie(cookie).with(TestTokens.bearer(TestTokens.malformed())))
                .andExpect(status().isOk());
    }

    @Test
    void refreshWithoutACookieIs401AndLogoutIs204() throws Exception {
        send("/auth/refresh", null, null)
                .andExpect(status().isUnauthorized())
                .andExpect(problem("INVALID_REFRESH_TOKEN"));
        send("/auth/logout", null, null).andExpect(status().isNoContent());
    }

    @Test
    void emailCanBeRegisteredOnceWhateverItsCase() throws Exception {
        register().andExpect(status().isCreated());

        send("/auth/register", credentials(email.toUpperCase(Locale.ROOT), PASSWORD), null)
                .andExpect(status().isConflict())
                .andExpect(problem("EMAIL_TAKEN"));
        login(email.toUpperCase(Locale.ROOT), PASSWORD).andExpect(status().isOk());
    }

    @Test
    void wrongPasswordAndUnknownEmailGetTheSameAnswer() throws Exception {
        register();

        String wrongPassword = login(email, "wrong password")
                .andExpect(status().isUnauthorized())
                .andExpect(problem("BAD_CREDENTIALS"))
                .andReturn().getResponse().getContentAsString();
        String unknownEmail = login("nobody@example.com", PASSWORD)
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        assertThat(unknownEmail).isEqualTo(wrongPassword);

        // Longer than BCrypt reads: still a normal 401.
        login(email, "x".repeat(100)).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "{\"password\":\"long enough\"}                                        | email is required",
            "{\"email\":\"not-an-email\",\"password\":\"long enough\"}             | email must be a valid email address",
            "{\"email\":\"ada@example.com\"}                                       | password is required",
            "{\"email\":\"ada@example.com\",\"password\":\"short\"}                | password must be at least 8 characters",
            // 37 characters, but 74 bytes
            "{\"email\":\"ada@example.com\",\"password\":\"şşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşşş\"} | password must be at most 72 bytes"
    })
    void invalidRegistrationIs400(String body, String message) throws Exception {
        send("/auth/register", body, null)
                .andExpect(status().isBadRequest())
                .andExpect(problem("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString(message)));
    }

    @Test
    void nulCharacterInTheLoginEmailIs400() throws Exception {
        send("/auth/login", "{\"email\":\"a\\u0000@example.com\",\"password\":\"long enough\"}", null)
                .andExpect(status().isBadRequest())
                .andExpect(problem("INVALID_INPUT"));
    }

    @Test
    void demoSignInCannotOpenARegisteredAccount() throws Exception {
        String userId = JsonPath.read(register().andReturn().getResponse().getContentAsString(), "$.userId");

        send("/dev/token", "{\"userId\":\"" + userId + "\"}", null)
                .andExpect(status().isForbidden())
                .andExpect(problem("FORBIDDEN"));
    }

    @Test
    void sameTokenUsedAtOnceLeavesOneUsableToken() throws Exception {
        Cookie cookie = register().andReturn().getResponse().getCookie(COOKIE);

        assertThat(atTheSameTime(() -> statusOf(refresh(cookie)), () -> statusOf(refresh(cookie)),
                () -> statusOf(refresh(cookie))))
                .containsExactly(200, 200, 200);
        assertThat(usableTokens()).isOne();
    }

    @Test
    void sameEmailRegisteredTwiceAtOnceWorksOnlyOnce() throws Exception {
        assertThat(atTheSameTime(() -> statusOf(register()), () -> statusOf(register()), () -> statusOf(register())))
                .containsExactlyInAnyOrder(201, 409, 409);
    }

    @Test
    void reuseDuringARefreshLeavesNoUsableToken() throws Exception {
        Cookie first = register().andReturn().getResponse().getCookie(COOKIE);
        for (int round = 0; round < 10; round++) {
            Cookie used = first;
            Cookie current = refresh(used).andExpect(status().isOk()).andReturn().getResponse().getCookie(COOKIE);
            letTheGraceTimePass();

            atTheSameTime(() -> statusOf(refresh(used)), () -> statusOf(refresh(current)));

            assertThat(usableTokens()).isZero();
            first = login(email, PASSWORD).andReturn().getResponse().getCookie(COOKIE);
        }
    }

    /** Moves every revocation so far into the past, as if a minute had gone by. */
    private void letTheGraceTimePass() {
        jdbc.update("UPDATE refresh_tokens SET revoked_at = revoked_at - interval '1 minute' "
                + "WHERE user_id = (SELECT id FROM users WHERE email = ?)", email);
    }

    private int usableTokens() {
        return jdbc.queryForObject("SELECT count(*) FROM refresh_tokens t JOIN users u ON u.id = t.user_id "
                + "WHERE u.email = ? AND t.revoked_at IS NULL", Integer.class, email);
    }

    @SafeVarargs
    private static List<Integer> atTheSameTime(Callable<Integer>... calls) throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(calls.length)) {
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> answer : pool.invokeAll(List.of(calls))) {
                statuses.add(answer.get());
            }
            return statuses;
        }
    }

    private static int statusOf(ResultActions result) {
        return result.andReturn().getResponse().getStatus();
    }

    private ResultActions register() throws Exception {
        return send("/auth/register", credentials(email, PASSWORD), null);
    }

    private ResultActions login(String email, String password) throws Exception {
        return send("/auth/login", credentials(email, password), null);
    }

    private ResultActions refresh(Cookie cookie) throws Exception {
        return send("/auth/refresh", null, cookie);
    }

    private ResultActions createProfile(String accessToken) throws Exception {
        return mockMvc.perform(post("/profiles").with(TestTokens.bearer(accessToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"Ada\",\"primaryCategory\":\"Music\",\"skillRole\":\"Guitarist\"}"));
    }

    private ResultActions send(String path, String json, Cookie cookie) throws Exception {
        MockHttpServletRequestBuilder request = post(path);
        if (json != null) {
            request.contentType(MediaType.APPLICATION_JSON).content(json);
        }
        if (cookie != null) {
            request.cookie(cookie);
        }
        return mockMvc.perform(request);
    }

    private static String credentials(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }
}
