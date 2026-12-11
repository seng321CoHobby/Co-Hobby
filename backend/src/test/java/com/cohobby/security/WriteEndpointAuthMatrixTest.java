package com.cohobby.security;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.config.DevJwtConfig;
import com.cohobby.config.DevJwtProperties;
import com.cohobby.config.SecurityConfig;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.DevTokenService;
import com.cohobby.support.OpenApiContract;
import com.cohobby.support.OpenApiContract.Operation;
import com.cohobby.support.TestTokens;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Role matrix, part 1 (NFR-S-01): every operation that api/openapi.yaml secures answers 401 with a
 * Problem body when the token is missing or invalid, and lets a valid token through. The
 * operations come from the contract, so a new secured operation is covered without editing this
 * test. The 403 part (OWNER-only operations, NFR-S-02) needs the group and project data of
 * US-04 to US-07 and is added with them.
 */
@WebMvcTest
@Import({SecurityConfig.class, DevJwtConfig.class, DevTokenService.class, ProblemWriter.class})
@ActiveProfiles("dev")
class WriteEndpointAuthMatrixTest {

    /** An invalid way to call a secured operation and the 401 code it must produce. */
    enum BadToken {
        MISSING("UNAUTHENTICATED", tokens -> null),
        MALFORMED("INVALID_TOKEN", tokens -> TestTokens.malformed()),
        EXPIRED("INVALID_TOKEN", TestTokens::expired),
        WRONG_ISSUER("INVALID_TOKEN", TestTokens::wrongIssuer),
        SUBJECT_NOT_A_UUID("INVALID_TOKEN", TestTokens::nonUuidSubject);

        final String code;
        final Function<TestTokens, String> token;

        BadToken(String code, Function<TestTokens, String> token) {
            this.code = code;
            this.token = token;
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private DevJwtProperties devJwtProperties;

    static Stream<Arguments> securedOperationsWithBadTokens() {
        return OpenApiContract.securedOperations().stream()
                .flatMap(operation -> Arrays.stream(BadToken.values()).map(bad -> Arguments.of(operation, bad)));
    }

    static List<Operation> securedOperations() {
        return OpenApiContract.securedOperations();
    }

    @ParameterizedTest(name = "{0} with {1} token -> 401")
    @MethodSource("securedOperationsWithBadTokens")
    void securedOperationRejectsAMissingOrInvalidToken(Operation operation, BadToken bad) throws Exception {
        String token = bad.token.apply(tokens());
        MockHttpServletRequestBuilder request = call(operation);
        if (token != null) {
            request = request.with(TestTokens.bearer(token));
        }

        mockMvc.perform(request)
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate",
                        bad == BadToken.MISSING ? "Bearer" : "Bearer error=\"invalid_token\""))
                .andExpect(problem(bad.code));
    }

    @ParameterizedTest(name = "{0} with a valid token is not 401")
    @MethodSource("securedOperations")
    void securedOperationLetsAValidTokenThrough(Operation operation) throws Exception {
        // The request is still wrong (empty body, unknown IDs), so a 4xx follows; only 401 would mean
        // the boundary rejected a valid token. 403 is allowed: an unknown user is not the OWNER.
        mockMvc.perform(call(operation).with(TestTokens.bearer(tokens().stranger())))
                .andExpect(result -> assertThat(result.getResponse().getStatus())
                        .as("%s with a valid token", operation)
                        .isNotEqualTo(401));
    }

    @Test
    void theMatrixCoversEveryWriteOperationOfTheContract() {
        // A guard: if the contract changes, this list shows which operations the matrix checks.
        assertThat(securedOperations()).extracting(Operation::operationId).containsExactlyInAnyOrder(
                "createProfile", "createGroup", "addGroupMember", "createProject",
                "updateProjectProgress", "shareProject");
        assertThat(OpenApiContract.operations()).filteredOn(op -> !op.secured())
                .extracting(Operation::operationId)
                .containsExactlyInAnyOrder("getTags", "listAvailableGroups", "getSharedProjectsFeed");
    }

    private MockHttpServletRequestBuilder call(Operation operation) {
        return request(HttpMethod.valueOf(operation.method().toUpperCase()), operation.samplePath())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}");
    }

    private TestTokens tokens() {
        return new TestTokens(jwtEncoder, devJwtProperties);
    }
}
