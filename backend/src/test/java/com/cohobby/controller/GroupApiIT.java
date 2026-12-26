package com.cohobby.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
 * US-02 end to end against a real PostgreSQL: the group, its OWNER and its open roles are
 * stored together, and nothing is stored for a rejected request. Skipped without Docker.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class GroupApiIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void groupIsStoredWithItsOwnerAndOpenRoles() throws Exception {
        UUID creatorId = UUID.randomUUID();
        String body = """
                {"groupName":"Ankara Indie Collective","description":"Weekend jams.","category":"Music",
                 "creatorSkillRole":"Guitarist","neededRoles":["Vocalist","Drummer"]}""";

        String response = postGroup(creatorId, body)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.creatorSkillRole").value("Guitarist"))
                .andExpect(jsonPath("$.members[0].memberRole").value("OWNER"))
                .andExpect(jsonPath("$.members[0].userId").value(creatorId.toString()))
                .andReturn().getResponse().getContentAsString();
        UUID groupId = UUID.fromString(objectMapper.readTree(response).get("id").asText());

        // Open roles come back in getTags order (Drummer before Vocalist).
        assertThat(objectMapper.readTree(response).get("neededRoles").toString())
                .isEqualTo("[\"Drummer\",\"Vocalist\"]");
        Map<String, Object> owner = jdbc.queryForMap(
                "SELECT m.user_id, m.member_role, r.name AS role FROM group_member m "
                        + "JOIN skill_role r ON r.id = m.skill_role_id WHERE m.group_id = ?", groupId);
        assertThat(owner).containsEntry("user_id", creatorId)
                .containsEntry("member_role", "OWNER")
                .containsEntry("role", "Guitarist");
        assertThat(jdbc.queryForList(
                "SELECT r.name FROM group_role_slot s JOIN skill_role r ON r.id = s.skill_role_id "
                        + "WHERE s.group_id = ? AND s.member_id IS NULL ORDER BY r.id", String.class, groupId))
                .containsExactly("Drummer", "Vocalist");
    }

    @Test
    void roleOfAnotherCategoryStoresNothing() throws Exception {
        UUID creatorId = UUID.randomUUID();

        postGroup(creatorId, """
                {"groupName":"Mixed","category":"Music","creatorSkillRole":"Guitarist","neededRoles":["Editor"]}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM group_member WHERE user_id = ?", Integer.class,
                creatorId)).isZero();
        assertThat(jdbc.queryForList("SELECT name FROM hobby_group", String.class))
                .doesNotContain("Mixed");
    }

    @Test
    void eachRequestCreatesItsOwnGroup() throws Exception {
        UUID creatorId = UUID.randomUUID();
        String body = """
                {"groupName":"Short film club","category":"Short Film","creatorSkillRole":"Director",
                 "neededRoles":["Editor","Actor"]}""";

        postGroup(creatorId, body).andExpect(status().isCreated());
        postGroup(creatorId, body).andExpect(status().isCreated());

        List<Integer> slotsPerGroup = jdbc.queryForList(
                "SELECT count(s.id)::int FROM hobby_group g JOIN group_member m ON m.group_id = g.id "
                        + "JOIN group_role_slot s ON s.group_id = g.id WHERE m.user_id = ? GROUP BY g.id",
                Integer.class, creatorId);
        assertThat(slotsPerGroup).containsExactly(2, 2);
    }

    private ResultActions postGroup(UUID userId, String body) throws Exception {
        return mockMvc.perform(post("/groups")
                .with(jwt().jwt(token -> token.subject(userId.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
