package com.cohobby.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * US-01 end to end against a real PostgreSQL: the tag seed, and a profile stored through the
 * whole stack. Skipped when Docker is not available.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Testcontainers(disabledWithoutDocker = true)
class ProfileApiIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void getTagsReturnsTheSeededCategories() throws Exception {
        mockMvc.perform(get("/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].category").value(hasItems("Music", "Short Film")))
                .andExpect(jsonPath("$[0].roles").value(hasItems("Guitarist", "Drummer", "Vocalist", "Bassist")))
                .andExpect(jsonPath("$[1].roles").value(hasItems("Director", "Editor", "Actor")));
    }

    @Test
    void profileIsStoredOncePerUser() throws Exception {
        UUID userId = UUID.randomUUID();
        String body = """
                {"displayName":"Deniz Yılmaz","bio":"Drummer in Ankara.","primaryCategory":"Music",
                 "skillRole":"Drummer","mediaUrls":["https://example.com/b","https://example.com/a"]}""";

        postProfile(userId, body)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.skillRole").value("Drummer"));
        postProfile(userId, body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("PROFILE_EXISTS"));

        assertThat(jdbc.queryForList(
                "SELECT m.url FROM profile_media_url m JOIN profile p ON p.id = m.profile_id "
                        + "WHERE p.user_id = ? ORDER BY m.position", String.class, userId))
                .containsExactly("https://example.com/b", "https://example.com/a");
    }

    @Test
    void parallelRequestsOfOneUserCreateOneProfile() throws Exception {
        UUID userId = UUID.randomUUID();
        String body = """
                {"displayName":"Deniz","primaryCategory":"Music","skillRole":"Drummer"}""";
        Callable<Integer> request = () -> postProfile(userId, body).andReturn().getResponse().getStatus();

        List<Integer> statuses = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            for (Future<Integer> result : pool.invokeAll(Collections.nCopies(8, request))) {
                statuses.add(result.get());
            }
        }

        assertThat(statuses).containsExactlyInAnyOrder(201, 400, 400, 400, 400, 400, 400, 400);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM profile WHERE user_id = ?", Integer.class, userId))
                .isEqualTo(1);
    }

    private ResultActions postProfile(UUID userId, String body) throws Exception {
        return mockMvc.perform(post("/profiles")
                .with(jwt().jwt(token -> token.subject(userId.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
