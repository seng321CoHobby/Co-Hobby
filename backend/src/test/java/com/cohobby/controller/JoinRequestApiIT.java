package com.cohobby.controller;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.support.PostgresIntegrationTest;
import com.cohobby.support.TestData;
import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** US-10 and US-11 end to end against a real PostgreSQL: asking, answering and what each side sees. */
class JoinRequestApiIT extends PostgresIntegrationTest {

    private final UUID owner = UUID.randomUUID();
    private final UUID drummer = UUID.randomUUID();
    private final UUID otherDrummer = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private TestData data;
    private UUID groupId;

    @BeforeEach
    void bandLookingForADrummerAndAVocalist() {
        data = new TestData(jdbc);
        data.profile(drummer).displayName("Bora").skill("Music", "Drummer").save();
        data.profile(otherDrummer).displayName("Can").skill("Music", "Drummer").save();
        groupId = data.group().name("Garage Riffs").owner(owner).needs("Drummer", "Vocalist").save();
    }

    @AfterEach
    void deleteTestData() {
        data.deleteAll();
    }

    @Test
    void ownerSeesTheRequestWithTheProfileAndApprovesIt() throws Exception {
        String sent = ask(drummer, "Drummer", " I have my own kit. ")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.unread").value(false))
                .andExpect(jsonPath("$.answeredAt").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        UUID requestId = UUID.fromString(JsonPath.read(sent, "$.id"));

        expectSummary(owner, 1, 0);
        call(owner, get("/join-requests/received"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(requestId.toString()))
                .andExpect(jsonPath("$[0].groupName").value("Garage Riffs"))
                .andExpect(jsonPath("$[0].category").value("Music"))
                .andExpect(jsonPath("$[0].skillRole").value("Drummer"))
                .andExpect(jsonPath("$[0].message").value("I have my own kit."))
                .andExpect(jsonPath("$[0].requester.userId").value(drummer.toString()))
                .andExpect(jsonPath("$[0].requester.displayName").value("Bora"));

        answer(owner, requestId, "approve")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.answeredAt").exists());

        assertThat(memberIn("Drummer")).isEqualTo(drummer);
        expectSummary(owner, 0, 0);
        expectSummary(drummer, 0, 1);
    }

    @Test
    void deniedRequestChangesNoMemberAndMayBeRepeated() throws Exception {
        UUID requestId = data.joinRequest(groupId, drummer, "Drummer");

        answer(owner, requestId, "deny").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DENIED"));

        assertThat(memberIn("Drummer")).isNull();
        ask(drummer, "Drummer", null).andExpect(status().isCreated()).andExpect(jsonPath("$.message").doesNotExist());
    }

    @Test
    void readingTheAnswersClearsTheCountButKeepsTheRequests() throws Exception {
        answer(owner, data.joinRequest(groupId, drummer, "Drummer"), "deny").andExpect(status().isOk());
        data.joinRequest(groupId, drummer, "Vocalist");
        expectSummary(drummer, 0, 1);

        call(drummer, post("/join-requests/sent/read")).andExpect(status().isNoContent());

        expectSummary(drummer, 0, 0);
        call(drummer, get("/join-requests/sent"))
                .andExpect(jsonPath("$[*].status", contains("PENDING", "DENIED")))
                .andExpect(jsonPath("$[*].unread", contains(false, false)));
        call(otherDrummer, get("/join-requests/sent")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void approvalClosesTheRequestsThatCanNoLongerSucceed() throws Exception {
        UUID approved = data.joinRequest(groupId, drummer, "Drummer");
        UUID sameUser = data.joinRequest(groupId, drummer, "Vocalist");
        UUID sameRole = data.joinRequest(groupId, otherDrummer, "Drummer");
        UUID unaffected = data.joinRequest(groupId, otherDrummer, "Vocalist");

        answer(owner, approved, "approve").andExpect(status().isOk());

        assertThat(statusOf(approved)).isEqualTo("APPROVED");
        assertThat(statusOf(sameUser)).isEqualTo("CLOSED");
        assertThat(statusOf(sameRole)).isEqualTo("CLOSED");
        assertThat(statusOf(unaffected)).isEqualTo("PENDING");
    }

    @Test
    void addingAMemberByUserIdAnswersTheRequestsToo() throws Exception {
        UUID theirs = data.joinRequest(groupId, drummer, "Drummer");
        UUID sameRole = data.joinRequest(groupId, otherDrummer, "Drummer");

        call(owner, json(post("/groups/" + groupId + "/members"),
                "{\"userId\":\"" + drummer + "\",\"skillRole\":\"Drummer\"}")).andExpect(status().isOk());

        assertThat(statusOf(theirs)).isEqualTo("APPROVED");
        assertThat(statusOf(sameRole)).isEqualTo("CLOSED");
    }

    @Test
    void askingIsRefusedWhenItCannotSucceed() throws Exception {
        UUID noProfile = UUID.randomUUID();
        ask(noProfile, "Drummer", null).andExpect(status().isConflict()).andExpect(problem("PROFILE_REQUIRED"));
        ask(drummer, "Bassist", null).andExpect(status().isBadRequest()).andExpect(problem("INVALID_INPUT"));
        call(drummer, json(post("/groups/" + UUID.randomUUID() + "/join-requests"), "{\"skillRole\":\"Drummer\"}"))
                .andExpect(status().isNotFound()).andExpect(problem("NOT_FOUND"));

        ask(drummer, "Drummer", null).andExpect(status().isCreated());
        ask(drummer, "Drummer", null).andExpect(status().isConflict()).andExpect(problem("REQUEST_PENDING"));

        call(owner, json(post("/groups/" + groupId + "/members"),
                "{\"userId\":\"" + drummer + "\",\"skillRole\":\"Drummer\"}")).andExpect(status().isOk());
        ask(drummer, "Vocalist", null).andExpect(status().isConflict()).andExpect(problem("ALREADY_MEMBER"));
        ask(otherDrummer, "Drummer", null).andExpect(status().isConflict()).andExpect(problem("ROLE_SLOT_FULL"));
    }

    @Test
    void onlyTheOwnerSeesAndAnswersRequests() throws Exception {
        UUID requestId = data.joinRequest(groupId, drummer, "Drummer");

        call(drummer, get("/join-requests/received")).andExpect(jsonPath("$", hasSize(0)));
        answer(drummer, requestId, "approve").andExpect(status().isForbidden()).andExpect(problem("FORBIDDEN"));
        answer(otherDrummer, requestId, "deny").andExpect(status().isForbidden()).andExpect(problem("FORBIDDEN"));
        answer(owner, UUID.randomUUID(), "approve").andExpect(status().isNotFound()).andExpect(problem("NOT_FOUND"));

        assertThat(statusOf(requestId)).isEqualTo("PENDING");
    }

    @Test
    void answeredRequestCannotBeAnsweredAgain() throws Exception {
        UUID requestId = data.joinRequest(groupId, drummer, "Drummer");
        answer(owner, requestId, "deny").andExpect(status().isOk());

        answer(owner, requestId, "approve").andExpect(status().isConflict()).andExpect(problem("REQUEST_ANSWERED"));

        assertThat(memberIn("Drummer")).isNull();
    }

    @Test
    void parallelApprovalsFillTheRoleOnce() throws Exception {
        List<UUID> requests = List.of(
                data.joinRequest(groupId, drummer, "Drummer"), data.joinRequest(groupId, otherDrummer, "Drummer"));
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(requests.size());
        List<Integer> codes = new ArrayList<>();
        try {
            List<Future<Integer>> answers = new ArrayList<>();
            for (UUID requestId : requests) {
                Callable<Integer> approve = () -> {
                    start.await();
                    return answer(owner, requestId, "approve").andReturn().getResponse().getStatus();
                };
                answers.add(pool.submit(approve));
            }
            start.countDown();
            for (Future<Integer> answer : answers) {
                codes.add(answer.get());
            }
        } finally {
            pool.shutdownNow();
        }

        assertThat(codes).containsExactlyInAnyOrder(200, 409);
        assertThat(requests).extracting(this::statusOf).containsExactlyInAnyOrder("APPROVED", "CLOSED");
    }

    private ResultActions ask(UUID userId, String role, String message) throws Exception {
        String body = message == null ? "{\"skillRole\":\"" + role + "\"}"
                : "{\"skillRole\":\"" + role + "\",\"message\":\"" + message + "\"}";
        return call(userId, json(post("/groups/" + groupId + "/join-requests"), body));
    }

    private ResultActions answer(UUID userId, UUID requestId, String answer) throws Exception {
        return call(userId, post("/join-requests/" + requestId + "/" + answer));
    }

    private void expectSummary(UUID userId, int pendingReceived, int unreadAnswers) throws Exception {
        call(userId, get("/join-requests/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingReceived").value(pendingReceived))
                .andExpect(jsonPath("$.unreadAnswers").value(unreadAnswers));
    }

    private ResultActions call(UUID userId, MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.with(jwt().jwt(token -> token.subject(userId.toString()))));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private String statusOf(UUID requestId) {
        return jdbc.queryForObject("SELECT status FROM join_request WHERE id = ?", String.class, requestId);
    }

    /** The member who fills this role, or null while it is open. */
    private UUID memberIn(String role) {
        return jdbc.queryForObject("SELECT m.user_id FROM group_role_slot s JOIN skill_role r ON r.id = s.skill_role_id"
                + " LEFT JOIN group_member m ON m.id = s.member_id WHERE s.group_id = ? AND r.name = ?",
                UUID.class, groupId, role);
    }
}
