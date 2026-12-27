package com.cohobby.security;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.support.OpenApiContract;
import com.cohobby.support.OpenApiContract.Operation;
import com.cohobby.support.PostgresIntegrationTest;
import com.cohobby.support.TestAccounts;
import com.cohobby.support.TestAccounts.Account;
import com.cohobby.support.TestData;
import com.cohobby.support.TestTokens;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * Role matrix, part 2 (NFR-S-02): every OWNER-only operation of api/openapi.yaml (the ones that
 * document a 403) answers 403 to a MEMBER of the group and to an unrelated user, and lets the
 * OWNER do it with exactly the same request. The second half proves that the 403 comes from the
 * caller's role and not from a bad request. Every caller is a registered account with the token it
 * got from POST /auth/register. Part 1 (401) is WriteEndpointAuthMatrixTest.
 *
 * <p>An operation without a controller yet is reported as skipped, and is checked as soon as its
 * story is merged.
 */
class OwnerOnlyMatrixIT extends PostgresIntegrationTest {

    /** A signed-in user who is not the OWNER of the group. */
    enum NonOwner {
        MEMBER,
        UNRELATED_USER
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private TestAccounts accounts;
    private Account owner;
    private Account member;
    private Account stranger;
    private Account newMember;

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    private TestData data;
    private UUID groupId;

    @BeforeEach
    void createGroupWithAMemberAndAnOpenRole() throws Exception {
        accounts = new TestAccounts(mockMvc, jdbcTemplate);
        owner = accounts.register();
        member = accounts.register();
        stranger = accounts.register();
        newMember = accounts.register();
        data = new TestData(jdbcTemplate);
        data.profile(newMember.userId()).skill("Music", "Vocalist").save();
        groupId = data.group()
                .owner(owner.userId())
                .member(member.userId(), "Drummer")
                .needs("Vocalist")
                .save();
    }

    @AfterEach
    void deleteTestData() {
        data.deleteAll();
        accounts.deleteAll();
    }

    static List<Operation> ownerOnlyOperations() {
        return OpenApiContract.operations().stream().filter(Operation::ownerOnly).toList();
    }

    static Stream<Arguments> ownerOnlyOperationsByNonOwners() {
        return ownerOnlyOperations().stream()
                .flatMap(operation -> Arrays.stream(NonOwner.values()).map(caller -> Arguments.of(operation, caller)));
    }

    @ParameterizedTest(name = "{0} by {1} -> 403")
    @MethodSource("ownerOnlyOperationsByNonOwners")
    void onlyTheOwnerMayCallIt(Operation operation, NonOwner caller) throws Exception {
        assumeImplemented(operation);

        Account account = caller == NonOwner.MEMBER ? member : stranger;
        mockMvc.perform(validRequest(operation).with(TestTokens.bearer(account.accessToken())))
                .andExpect(status().isForbidden())
                .andExpect(problem("FORBIDDEN"));
    }

    @ParameterizedTest(name = "{0} by the OWNER succeeds")
    @MethodSource("ownerOnlyOperations")
    void theOwnerMayCallItWithTheSameRequest(Operation operation) throws Exception {
        assumeImplemented(operation);

        mockMvc.perform(validRequest(operation).with(TestTokens.bearer(owner.accessToken())))
                .andExpect(status().is2xxSuccessful());
    }

    @Test
    void theMatrixCoversEveryOwnerOnlyOperationOfTheContract() {
        // A guard: if the contract changes, this list shows which operations the matrix checks.
        assertThat(ownerOnlyOperations()).extracting(Operation::operationId).containsExactlyInAnyOrder(
                "addGroupMember", "createProject", "updateProjectProgress", "shareProject",
                "approveJoinRequest", "denyJoinRequest");
    }

    /** A request that succeeds when the OWNER sends it, so that only the caller decides the answer. */
    private MockHttpServletRequestBuilder validRequest(Operation operation) {
        return switch (operation.operationId()) {
            case "addGroupMember" -> call(operation, groupId,
                    "{\"userId\":\"" + newMember.userId() + "\",\"skillRole\":\"Vocalist\"}");
            case "createProject" -> call(operation, null,
                    "{\"groupId\":\"" + groupId + "\",\"title\":\"First EP\"}");
            case "updateProjectProgress" -> call(operation, data.project(groupId).save(),
                    "{\"progressStage\":\"WEEK_1\"}");
            case "shareProject" -> call(operation, data.project(groupId).stage("COMPLETED").save(), null);
            case "approveJoinRequest", "denyJoinRequest" -> call(operation,
                    data.joinRequest(groupId, newMember.userId(), "Vocalist"), null);
            default -> throw new IllegalStateException("Add a valid request for " + operation);
        };
    }

    private static MockHttpServletRequestBuilder call(Operation operation, UUID pathId, String json) {
        String path = pathId == null
                ? operation.path() : operation.path().replaceAll("\\{[^}]+}", pathId.toString());
        MockHttpServletRequestBuilder request = request(HttpMethod.valueOf(operation.method().toUpperCase()), path);
        return json == null ? request : request.contentType(MediaType.APPLICATION_JSON).content(json);
    }

    private void assumeImplemented(Operation operation) {
        String path = withoutParameterNames(operation.path());
        boolean implemented = handlerMapping.getHandlerMethods().keySet().stream()
                .anyMatch(mapping -> mapping.getMethodsCondition().getMethods()
                                .contains(RequestMethod.valueOf(operation.method().toUpperCase()))
                        && mapping.getPatternValues().stream()
                                .anyMatch(pattern -> withoutParameterNames(pattern).equals(path)));
        assumeTrue(implemented, () -> operation + " has no controller yet");
    }

    private static String withoutParameterNames(String path) {
        return path.replaceAll("\\{[^}]+}", "{}");
    }
}
