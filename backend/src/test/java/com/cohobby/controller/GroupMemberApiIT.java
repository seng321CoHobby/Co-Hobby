package com.cohobby.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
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
 * US-04 end to end against a real PostgreSQL: the member is stored and fills the slot, and two
 * concurrent requests cannot fill the same slot (NFR-R-01). Skipped without Docker.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
class GroupMemberApiIT {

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
    void memberIsStoredAndFillsTheSlot() throws Exception {
        UUID ownerId = UUID.randomUUID();
        UUID groupId = createGroup(ownerId);
        UUID drummerId = userWithProfile("Drummer");

        addMember(ownerId, groupId, drummerId, "Drummer")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.neededRoles[0]").value("Vocalist"))
                .andExpect(jsonPath("$.members[1].userId").value(drummerId.toString()))
                .andExpect(jsonPath("$.members[1].memberRole").value("MEMBER"));

        assertThat(jdbc.queryForObject(
                "SELECT m.user_id FROM group_role_slot s JOIN group_member m ON m.id = s.member_id "
                        + "JOIN skill_role r ON r.id = s.skill_role_id WHERE s.group_id = ? AND r.name = 'Drummer'",
                UUID.class, groupId)).isEqualTo(drummerId);
    }

    @Test
    void rejectedRequestsStoreNothing() throws Exception {
        UUID ownerId = userWithProfile("Guitarist");
        UUID groupId = createGroup(ownerId);
        UUID drummerId = userWithProfile("Drummer");

        addMember(drummerId, groupId, drummerId, "Drummer").andExpect(status().isForbidden());
        addMember(ownerId, UUID.randomUUID(), drummerId, "Drummer").andExpect(status().isNotFound());
        addMember(ownerId, groupId, UUID.randomUUID(), "Drummer").andExpect(status().isNotFound());
        addMember(ownerId, groupId, drummerId, "Bassist").andExpect(status().isBadRequest());
        addMember(ownerId, groupId, ownerId, "Drummer")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_MEMBER"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM group_member WHERE group_id = ?", Integer.class,
                groupId)).isEqualTo(1);
    }

    @Test
    void secondMemberForAFilledRoleIs409() throws Exception {
        UUID ownerId = UUID.randomUUID();
        UUID groupId = createGroup(ownerId);
        UUID first = userWithProfile("Drummer");

        addMember(ownerId, groupId, first, "Drummer").andExpect(status().isOk());
        addMember(ownerId, groupId, userWithProfile("Drummer"), "Drummer")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROLE_SLOT_FULL"));
        addMember(ownerId, groupId, first, "Vocalist")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_MEMBER"));
    }

    @Test
    void concurrentRequestsFillTheSlotOnlyOnce() throws Exception {
        UUID ownerId = UUID.randomUUID();
        UUID groupId = createGroup(ownerId);
        int requests = 8;
        List<UUID> drummers = new ArrayList<>();
        for (int i = 0; i < requests; i++) {
            drummers.add(userWithProfile("Drummer"));
        }

        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(requests);
        List<Future<Integer>> statuses = new ArrayList<>();
        try {
            for (UUID drummer : drummers) {
                Callable<Integer> call = () -> {
                    start.await();
                    return addMember(ownerId, groupId, drummer, "Drummer").andReturn().getResponse().getStatus();
                };
                statuses.add(pool.submit(call));
            }
            start.countDown();
            List<Integer> codes = new ArrayList<>();
            for (Future<Integer> status : statuses) {
                codes.add(status.get());
            }
            assertThat(codes).containsOnly(200, 409).filteredOn(code -> code == 200).hasSize(1);
        } finally {
            pool.shutdownNow();
        }
        assertThat(jdbc.queryForObject("SELECT count(*) FROM group_member WHERE group_id = ? AND member_role = 'MEMBER'",
                Integer.class, groupId)).isEqualTo(1);
    }

    private UUID createGroup(UUID ownerId) throws Exception {
        String response = mockMvc.perform(post("/groups")
                        .with(jwt().jwt(token -> token.subject(ownerId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"groupName":"Ankara Indie Collective","category":"Music",
                                 "creatorSkillRole":"Guitarist","neededRoles":["Drummer","Vocalist"]}"""))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return UUID.fromString(objectMapper.readTree(response).get("id").asText());
    }

    private UUID userWithProfile(String role) throws Exception {
        UUID userId = UUID.randomUUID();
        createProfile(userId, role);
        return userId;
    }

    private void createProfile(UUID userId, String role) throws Exception {
        mockMvc.perform(post("/profiles")
                        .with(jwt().jwt(token -> token.subject(userId.toString())))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Player","primaryCategory":"Music","skillRole":"%s"}""".formatted(role)))
                .andExpect(status().isCreated());
    }

    private ResultActions addMember(UUID callerId, UUID groupId, UUID userId, String role) throws Exception {
        return mockMvc.perform(post("/groups/" + groupId + "/members")
                .with(jwt().jwt(token -> token.subject(callerId.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"userId":"%s","skillRole":"%s"}""".formatted(userId, role)));
    }
}
