package com.cohobby.controller;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.config.JwtConfig;
import com.cohobby.config.SecurityConfig;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.JoinRequestService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Input checks of the join request operations; the rules are tested in JoinRequestApiIT. */
@WebMvcTest(JoinRequestController.class)
@Import({SecurityConfig.class, JwtConfig.class, ProblemWriter.class})
@ActiveProfiles("test")
class JoinRequestApiMockMvcTest {

    private static final String JOIN_URL = "/groups/" + UUID.randomUUID() + "/join-requests";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JoinRequestService joinRequestService;

    @Test
    void missingRoleReturns400() throws Exception {
        expectInvalid(send(JOIN_URL, "{\"message\":\"Hi\"}"), "skillRole is required");
    }

    @Test
    void messageOver500CharactersReturns400() throws Exception {
        expectInvalid(send(JOIN_URL, "{\"skillRole\":\"Drummer\",\"message\":\"" + "a".repeat(501) + "\"}"),
                "message must be at most 500 characters");
    }

    @Test
    void requestIdThatIsNotAUuidReturns400() throws Exception {
        expectInvalid(send("/join-requests/not-a-uuid/approve", ""), "Parameter requestId has an invalid value.");
    }

    private void expectInvalid(ResultActions result, String detail) throws Exception {
        result.andExpect(status().isBadRequest())
                .andExpect(problem("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString(detail)));
        verifyNoInteractions(joinRequestService);
    }

    private ResultActions send(String url, String body) throws Exception {
        return mockMvc.perform(post(url)
                .with(jwt().jwt(token -> token.subject(UUID.randomUUID().toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
