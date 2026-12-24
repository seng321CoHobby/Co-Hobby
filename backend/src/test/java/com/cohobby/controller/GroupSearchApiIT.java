package com.cohobby.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * US-03 end to end against a real PostgreSQL: the search query returns only groups of the category
 * that still have the role open, and a filled vacancy no longer counts. Skipped without Docker.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class GroupSearchApiIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void startWithoutGroups() {
        jdbc.update("DELETE FROM hobby_group");
    }

    @Test
    void searchReturnsOnlyGroupsWithTheRoleStillOpen() throws Exception {
        createGroup("Ankara Indie Collective", "Music", "Guitarist", "\"Drummer\",\"Vocalist\"");
        UUID garageBand = createGroup("Kadikoy Garage Band", "Music", "Bassist", "\"Drummer\",\"Guitarist\"");
        createGroup("Night Shift Films", "Short Film", "Director", "\"Editor\"");
        fillRole(garageBand, "Drummer");

        // Kadikoy's Drummer vacancy is filled, so only Ankara still needs a Drummer.
        mockMvc.perform(get("/groups").param("category", "Music").param("seekingRole", "Drummer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].groupName").value("Ankara Indie Collective"))
                .andExpect(jsonPath("$[0].neededRoles[0]").value("Drummer"));

        // Without a role, every Music group with any open role, by name; Kadikoy still needs a Guitarist.
        mockMvc.perform(get("/groups").param("category", "Music"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].groupName").value("Ankara Indie Collective"))
                .andExpect(jsonPath("$[1].groupName").value("Kadikoy Garage Band"))
                .andExpect(jsonPath("$[1].neededRoles.length()").value(1))
                .andExpect(jsonPath("$[1].neededRoles[0]").value("Guitarist"))
                .andExpect(jsonPath("$[1].members.length()").value(2));
    }

    @Test
    void searchWithNoMatchReturnsAnEmptyList() throws Exception {
        createGroup("Night Shift Films", "Short Film", "Director", "\"Editor\"");

        mockMvc.perform(get("/groups").param("category", "Short Film").param("seekingRole", "Actor"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void searchInAnUnknownCategoryReturns400() throws Exception {
        mockMvc.perform(get("/groups").param("category", "Painting"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    private UUID createGroup(String name, String category, String creatorRole, String neededRoles)
            throws Exception {
        String body = """
                {"groupName":"%s","category":"%s","creatorSkillRole":"%s","neededRoles":[%s]}"""
                .formatted(name, category, creatorRole, neededRoles);
        String response = mockMvc.perform(post("/groups")
                        .with(jwt().jwt(token -> token.subject(UUID.randomUUID().toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(objectMapper.readTree(response).get("id").asText());
    }

    /** Adds a MEMBER in this role and puts them in the vacancy, as US-04 will. */
    private void fillRole(UUID groupId, String roleName) {
        UUID memberId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO group_member (id, group_id, category_id, user_id, member_role, skill_role_id)
                SELECT ?, g.id, g.category_id, ?, 'MEMBER', r.id
                FROM hobby_group g JOIN skill_role r ON r.category_id = g.category_id AND r.name = ?
                WHERE g.id = ?""", memberId, UUID.randomUUID(), roleName, groupId);
        jdbc.update("""
                UPDATE group_role_slot SET member_id = ?
                WHERE group_id = ? AND skill_role_id = (SELECT skill_role_id FROM group_member WHERE id = ?)""",
                memberId, groupId, memberId);
    }
}
