package com.cohobby.contract;

import static com.cohobby.support.ProblemAssertions.problem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.config.DevJwtConfig;
import com.cohobby.config.DevJwtProperties;
import com.cohobby.config.SecurityConfig;
import com.cohobby.dto.ProblemResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ConflictException;
import com.cohobby.error.GlobalExceptionHandler;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.DevTokenService;
import com.cohobby.support.ProblemAssertions;
import com.cohobby.support.TestTokens;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MissingServletRequestParameterException;

/**
 * Every error answer is a Problem as api/openapi.yaml defines it (NFR-R-02): the errors the web
 * layer produces itself through MockMvc, and the 400 and 409 answers of the exception handler,
 * serialized with the application's ObjectMapper. Story tests use ProblemAssertions.problem(code)
 * for their own 400/403/404/409 cases.
 */
@WebMvcTest
@Import({SecurityConfig.class, DevJwtConfig.class, DevTokenService.class, ProblemWriter.class})
@ActiveProfiles("dev")
class ProblemSchemaContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private DevJwtProperties devJwtProperties;

    // ---- Errors produced by the web layer ----

    @Test
    void bodyThatIsNotJsonIsA400Problem() throws Exception {
        mockMvc.perform(post("/dev/token").contentType(MediaType.APPLICATION_JSON).content("not json"))
                .andExpect(status().isBadRequest())
                .andExpect(problem("MALFORMED_BODY"));
    }

    @Test
    void unsupportedMediaTypeIsA415Problem() throws Exception {
        mockMvc.perform(post("/dev/token").contentType(MediaType.TEXT_PLAIN).content("hello"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(problem("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    void wrongMethodIsA405Problem() throws Exception {
        mockMvc.perform(get("/dev/token").with(TestTokens.bearer(tokens().stranger())))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(problem("METHOD_NOT_ALLOWED"));
    }

    @Test
    void unknownPathIsA404Problem() throws Exception {
        mockMvc.perform(post("/qa-02/unknown").with(TestTokens.bearer(tokens().stranger())))
                .andExpect(status().isNotFound())
                .andExpect(problem("NOT_FOUND"));
    }

    // ---- 400 and 409 answers of the exception handler ----

    static Stream<Arguments> handlerAnswers() throws Exception {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        return Stream.of(
                Arguments.of("400 raised by a service", HttpStatus.BAD_REQUEST, "INVALID_INPUT",
                        handler.handleApiException(new BadRequestException("neededRoles must contain at least one role"))),
                Arguments.of("400 with its own code", HttpStatus.BAD_REQUEST, "PROFILE_EXISTS",
                        handler.handleApiException(new BadRequestException(
                                "Profile Already Exists", "PROFILE_EXISTS", "You already have a profile."))),
                Arguments.of("400 missing query parameter", HttpStatus.BAD_REQUEST, "INVALID_INPUT",
                        handler.handleMissingParameter(new MissingServletRequestParameterException("category", "String"))),
                Arguments.of("409 raised by a service", HttpStatus.CONFLICT, "ROLE_SLOT_FULL",
                        handler.handleApiException(new ConflictException(
                                "Role Slot Full", "ROLE_SLOT_FULL", "The Drummer role is already filled."))),
                Arguments.of("409 from a database constraint", HttpStatus.CONFLICT, "CONFLICT",
                        handler.handleDataIntegrity(new DataIntegrityViolationException("uq_group_member_user"))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("handlerAnswers")
    void handlerAnswerIsAProblem(String name, HttpStatus status, String code, ResponseEntity<ProblemResponse> answer)
            throws Exception {
        assertThat(answer.getStatusCode()).isEqualTo(status);
        assertThat(answer.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_PROBLEM_JSON);

        var body = objectMapper.readTree(objectMapper.writeValueAsString(answer.getBody()));
        ProblemAssertions.assertMatchesSchema(body);
        assertThat(body.get("status").asInt()).isEqualTo(status.value());
        assertThat(body.get("code").asText()).isEqualTo(code);
    }

    private TestTokens tokens() {
        return new TestTokens(jwtEncoder, devJwtProperties);
    }
}
