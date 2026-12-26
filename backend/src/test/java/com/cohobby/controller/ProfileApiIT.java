package com.cohobby.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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
@ActiveProfiles("test")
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

    @Test
    void getTagsKeepsTheSeedOrder() throws Exception {
        mockMvc.perform(get("/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Music"))
                .andExpect(jsonPath("$[0].roles").value(contains("Guitarist", "Drummer", "Vocalist", "Bassist")))
                .andExpect(jsonPath("$[1].category").value("Short Film"))
                .andExpect(jsonPath("$[1].roles").value(contains("Director", "Editor", "Actor")))
                .andExpect(jsonPath("$[2].category").value("Game Development"))
                .andExpect(jsonPath("$[2].roles")
                        .value(contains("Programmer", "Game Designer", "2D/3D Artist", "Sound Designer")))
                .andExpect(jsonPath("$[3].category").value("Dance"))
                .andExpect(jsonPath("$[3].roles").value(contains("Dancer", "Choreographer", "Dance Instructor")))
                .andExpect(jsonPath("$[4].category").value("Theatre"))
                .andExpect(jsonPath("$[4].roles")
                        .value(contains("Stage Actor", "Stage Director", "Playwright", "Set Designer")))
                .andExpect(jsonPath("$[5].category").value("Sports"))
                .andExpect(jsonPath("$[5].roles")
                        .value(contains("Goalkeeper", "Defender", "Midfielder", "Forward")))
                .andExpect(jsonPath("$[6].category").value("Hiking"))
                .andExpect(jsonPath("$[6].roles").value(contains("Hike Leader", "Hiker")));
    }

    @Test
    void storedProfileMatchesTheResponse() throws Exception {
        UUID userId = UUID.randomUUID();
        postProfile(userId, """
                {"displayName":"  Ece Kaya  ","bio":"  Editor of short films.  ","primaryCategory":"Short Film",
                 "skillRole":"Editor","mediaUrls":["HTTPS://Example.com/Reel"]}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.displayName").value("Ece Kaya"))
                .andExpect(jsonPath("$.bio").value("Editor of short films."))
                .andExpect(jsonPath("$.primaryCategory").value("Short Film"))
                .andExpect(jsonPath("$.skillRole").value("Editor"))
                .andExpect(jsonPath("$.mediaUrls[0]").value("HTTPS://Example.com/Reel"));

        Map<String, Object> row = jdbc.queryForMap("""
                SELECT p.display_name, p.bio, c.name AS category, r.name AS role
                FROM profile p
                JOIN tag_category c ON c.id = p.category_id
                JOIN skill_role r ON r.id = p.skill_role_id
                WHERE p.user_id = ?""", userId);
        assertThat(row).containsEntry("display_name", "Ece Kaya")
                .containsEntry("bio", "Editor of short films.")
                .containsEntry("category", "Short Film")
                .containsEntry("role", "Editor");
    }

    @Test
    void blankBioIsStoredAsNull() throws Exception {
        UUID userId = UUID.randomUUID();
        postProfile(userId, """
                {"displayName":"Deniz","bio":"   ","primaryCategory":"Music","skillRole":"Bassist","mediaUrls":[]}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bio").doesNotExist())
                .andExpect(jsonPath("$.mediaUrls").isEmpty());

        assertThat(jdbc.queryForObject("SELECT bio FROM profile WHERE user_id = ?", String.class, userId)).isNull();
    }

    @Test
    void longestAllowedValuesFitTheColumns() throws Exception {
        UUID userId = UUID.randomUUID();
        String name = "ş".repeat(100);
        String bio = "ğ".repeat(1000);
        String url = "https://example.com/" + "a".repeat(2048 - "https://example.com/".length());
        postProfile(userId, """
                {"displayName":"%s","bio":"%s","primaryCategory":"Music","skillRole":"Vocalist","mediaUrls":["%s"]}"""
                .formatted(name, bio, url))
                .andExpect(status().isCreated());

        assertThat(jdbc.queryForObject("SELECT display_name FROM profile WHERE user_id = ?", String.class, userId))
                .isEqualTo(name);
        assertThat(jdbc.queryForObject("""
                SELECT m.url FROM profile_media_url m JOIN profile p ON p.id = m.profile_id
                WHERE p.user_id = ?""", String.class, userId)).isEqualTo(url);
    }

    @Test
    void rejectedRequestsStoreNothing() throws Exception {
        UUID userId = UUID.randomUUID();
        postProfile(userId, """
                {"displayName":"Deniz","primaryCategory":"Short Film","skillRole":"Drummer"}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("skillRole Drummer")));
        postProfile(userId, """
                {"displayName":"Deniz","primaryCategory":"Painting","skillRole":"Drummer"}""")
                .andExpect(status().isBadRequest());
        postProfile(userId, """
                {"displayName":"Deniz","primaryCategory":"music","skillRole":"drummer"}""")
                .andExpect(status().isBadRequest());
        postProfile(userId, """
                {"displayName":"Deniz","primaryCategory":"Music","skillRole":"Drummer",
                 "mediaUrls":["https://example.com/a","https://example.com/a"]}""")
                .andExpect(status().isBadRequest());

        assertThat(jdbc.queryForObject("SELECT count(*) FROM profile WHERE user_id = ?", Integer.class, userId))
                .isZero();

        // The user can still create a profile after the rejected attempts.
        postProfile(userId, """
                {"displayName":"Deniz","primaryCategory":"Music","skillRole":"Drummer"}""")
                .andExpect(status().isCreated());
    }

    @Test
    void createProfileWithoutATokenStoresNothing() throws Exception {
        Integer before = jdbc.queryForObject("SELECT count(*) FROM profile", Integer.class);
        mockMvc.perform(post("/profiles").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"displayName\":\"Deniz\",\"primaryCategory\":\"Music\",\"skillRole\":\"Drummer\"}"))
                .andExpect(status().isUnauthorized());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM profile", Integer.class)).isEqualTo(before);
    }

    private ResultActions postProfile(UUID userId, String body) throws Exception {
        return mockMvc.perform(post("/profiles")
                .with(jwt().jwt(token -> token.subject(userId.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
