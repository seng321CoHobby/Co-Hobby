package com.cohobby.security;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.support.OpenApiContract;
import com.cohobby.support.OpenApiContract.Operation;
import com.cohobby.support.PostgresIntegrationTest;
import com.cohobby.support.TestTokens;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * The security boundary of the whole running application (every controller, filter and the real
 * database), not only the web slice: secured operations answer 401 without a token, public ones
 * answer without one. The public /auth operations are left out here, because they use 401 for bad
 * credentials; AuthApiIT covers them.
 */
class SecurityBoundaryIT extends PostgresIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    static List<Operation> securedOperations() {
        return OpenApiContract.securedOperations();
    }

    static List<Operation> publicOperations() {
        return OpenApiContract.operations().stream()
                .filter(operation -> !operation.secured() && !operation.path().startsWith("/auth/"))
                .toList();
    }

    @ParameterizedTest(name = "{0} without a token -> 401")
    @MethodSource("securedOperations")
    void securedOperationNeedsAToken(Operation operation) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(operation.method().toUpperCase()), operation.samplePath())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(problem("UNAUTHENTICATED"));
    }

    @ParameterizedTest(name = "{0} with a malformed token -> 401")
    @MethodSource("securedOperations")
    void securedOperationRejectsAMalformedToken(Operation operation) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(operation.method().toUpperCase()), operation.samplePath())
                        .with(TestTokens.bearer(TestTokens.malformed()))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(problem("INVALID_TOKEN"));
    }

    @ParameterizedTest(name = "{0} needs no token")
    @MethodSource("publicOperations")
    void publicOperationNeedsNoToken(Operation operation) throws Exception {
        mockMvc.perform(request(HttpMethod.valueOf(operation.method().toUpperCase()), operation.samplePath()))
                .andExpect(result -> assertThat(result.getResponse().getStatus())
                        .as("%s without a token", operation)
                        .isNotIn(401, 403));
    }
}
