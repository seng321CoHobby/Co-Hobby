package com.cohobby.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.config.JwtConfig;
import com.cohobby.config.AuthProperties;
import com.cohobby.config.SecurityConfig;
import com.cohobby.error.ProblemWriter;
import com.cohobby.repository.UserRepository;
import com.cohobby.service.AccessTokenService;
import com.cohobby.service.DevTokenService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Example MockMvc test: the security boundary (DD-03) and Problem error bodies, with tokens
 * from the demo sign-in. Uses a web slice, so it needs no database. Paths are relative to /api/v1.
 */
@WebMvcTest(DevTokenController.class)
@Import({SecurityConfig.class, JwtConfig.class, AccessTokenService.class, DevTokenService.class, ProblemWriter.class})
@ActiveProfiles("test")
class SecurityBoundaryMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private AuthProperties authProperties;

    @Test
    void devStubIssuesBearerTokenForRequestedUser() throws Exception {
        mockMvc.perform(post("/dev/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"3fa85f64-5717-4562-b3fc-2c963f66afa6\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.userId").value("3fa85f64-5717-4562-b3fc-2c963f66afa6"))
                .andExpect(jsonPath("$.accessToken").value(not(emptyOrNullString())));
    }

    @Test
    void demoSignInRefusesARegisteredUser() throws Exception {
        UUID registered = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
        when(userRepository.existsById(registered)).thenReturn(true);

        mockMvc.perform(post("/dev/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"" + registered + "\"}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void writeOperationWithoutTokenReturns401Problem() throws Exception {
        mockMvc.perform(post("/profiles").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void invalidTokenReturns401Problem() throws Exception {
        mockMvc.perform(post("/profiles").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
    }

    @Test
    void tokenWhoseSubjectIsNotUuidIsRejected() throws Exception {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(authProperties.issuer())
                .subject("alice")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        mockMvc.perform(post("/profiles").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
    }

    @Test
    void validDevTokenPassesTheBoundary() throws Exception {
        String token = issueToken();

        // A path no story will ever add: passing authentication ends in a 404 Problem.
        mockMvc.perform(post("/skeleton-test/unknown").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void publicOperationsNeedNoToken() throws Exception {
        // getTags, listAvailableGroups and getSharedProjectsFeed skip authentication. Only the
        // absence of 401/403 is checked, so this keeps passing once their controllers exist.
        for (String path : new String[] {"/tags", "/groups", "/feed/projects"}) {
            mockMvc.perform(get(path))
                    .andExpect(result -> assertThat(result.getResponse().getStatus())
                            .as("GET %s must not require a token", path)
                            .isNotIn(401, 403));
        }
    }

    private String issueToken() throws Exception {
        String body = mockMvc.perform(post("/dev/token"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        return json.get("accessToken").asText();
    }
}
