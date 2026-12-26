package com.cohobby.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Registers real accounts through POST /auth/register, for tests that need real access tokens. */
public final class TestAccounts {

    public record Account(UUID userId, String accessToken) {
    }

    private final MockMvc mockMvc;
    private final JdbcTemplate jdbc;
    private final List<UUID> created = new ArrayList<>();

    public TestAccounts(MockMvc mockMvc, JdbcTemplate jdbc) {
        this.mockMvc = mockMvc;
        this.jdbc = jdbc;
    }

    /** A new account with a unique email. */
    public Account register() throws Exception {
        String body = mockMvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + UUID.randomUUID() + "@example.com\",\"password\":\"test-password\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        UUID userId = UUID.fromString(JsonPath.read(body, "$.userId"));
        created.add(userId);
        return new Account(userId, JsonPath.read(body, "$.accessToken"));
    }

    /** Deletes the accounts created here; their refresh tokens go with them. */
    public void deleteAll() {
        created.forEach(id -> jdbc.update("DELETE FROM users WHERE id = ?", id));
        created.clear();
    }
}
