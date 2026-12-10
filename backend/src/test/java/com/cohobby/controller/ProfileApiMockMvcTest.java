package com.cohobby.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.config.DevJwtConfig;
import com.cohobby.config.DevJwtProperties;
import com.cohobby.config.SecurityConfig;
import com.cohobby.dto.NewProfile;
import com.cohobby.dto.ProfileResponse;
import com.cohobby.dto.TagCategoryResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.ProfileService;
import com.cohobby.service.TagService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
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
import org.springframework.test.web.servlet.ResultActions;

/** getTags and createProfile over HTTP: status codes and bodies from api/openapi.yaml. */
@WebMvcTest({TagController.class, ProfileController.class})
@Import({SecurityConfig.class, DevJwtConfig.class, ProblemWriter.class})
@ActiveProfiles("dev")
class ProfileApiMockMvcTest {

    private static final UUID USER_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");

    private static final String VALID_PROFILE = """
            {"displayName":"Alex Rivera","primaryCategory":"Music","skillRole":"Guitarist",
             "mediaUrls":["https://example.com/guitar-demo.mp4"]}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TagService tagService;

    @MockitoBean
    private ProfileService profileService;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private DevJwtProperties devJwtProperties;

    @Test
    void getTagsReturns200WithoutAToken() throws Exception {
        when(tagService.getTags())
                .thenReturn(List.of(new TagCategoryResponse("Music", List.of("Guitarist", "Drummer"))));

        mockMvc.perform(get("/tags"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Music"))
                .andExpect(jsonPath("$[0].roles[1]").value("Drummer"));
    }

    @Test
    void getTagsWithAQueryParameterReturns400() throws Exception {
        mockMvc.perform(get("/tags").param("category", "Music"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
        verifyNoInteractions(tagService);
    }

    @Test
    void validProfileReturns201() throws Exception {
        when(profileService.createProfile(eq(USER_ID), any(NewProfile.class))).thenReturn(new ProfileResponse(
                UUID.fromString("a8bea085-e3d3-41c0-8261-ea01419d1a70"), USER_ID, "Alex Rivera", null,
                "Music", "Guitarist", List.of("https://example.com/guitar-demo.mp4")));

        postProfile(VALID_PROFILE)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("a8bea085-e3d3-41c0-8261-ea01419d1a70"))
                .andExpect(jsonPath("$.userId").value(USER_ID.toString()))
                .andExpect(jsonPath("$.bio").doesNotExist())
                .andExpect(jsonPath("$.mediaUrls[0]").value("https://example.com/guitar-demo.mp4"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "{\"primaryCategory\":\"Music\",\"skillRole\":\"Guitarist\"}            | displayName is required",
            "{\"displayName\":\"Alex\",\"skillRole\":\"Guitarist\"}                 | primaryCategory is required",
            "{\"displayName\":\"Alex\",\"primaryCategory\":\"Music\"}               | skillRole is required",
            "{\"displayName\":\" \",\"primaryCategory\":\"Music\",\"skillRole\":\"Guitarist\"} | displayName is required"
    })
    void missingRequiredFieldReturns400(String body, String message) throws Exception {
        postProfile(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString(message)));
        verifyNoInteractions(profileService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"youtube deniz kayit\"", "\"ftp://example.com/a\"", "\"https:demo\"", "null"})
    void invalidMediaUrlReturns400(String url) throws Exception {
        postProfile("""
                {"displayName":"Alex","primaryCategory":"Music","skillRole":"Guitarist","mediaUrls":[%s]}"""
                .formatted(url))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString("mediaUrls[0]")));
        verifyNoInteractions(profileService);
    }

    @ParameterizedTest
    @CsvSource({"displayName, 101", "bio, 1001"})
    void tooLongTextReturns400(String field, int length) throws Exception {
        String displayName = field.equals("displayName") ? "a".repeat(length) : "Alex";
        String bio = field.equals("bio") ? "a".repeat(length) : "";

        postProfile("""
                {"displayName":"%s","bio":"%s","primaryCategory":"Music","skillRole":"Guitarist"}"""
                .formatted(displayName, bio))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString(field + " must be at most")));
        verifyNoInteractions(profileService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"displayName", "bio", "primaryCategory", "skillRole"})
    void nulCharacterReturns400(String field) throws Exception {
        String body = """
                {"displayName":"Alex","bio":"Hi","primaryCategory":"Music","skillRole":"Guitarist"}"""
                .replace("\"" + field + "\":\"", "\"" + field + "\":\"\\u0000");

        postProfile(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString(field + " must not contain")));
        verifyNoInteractions(profileService);
    }

    @Test
    void bodyThatIsNotJsonReturns400() throws Exception {
        postProfile("not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_BODY"));
    }

    @Test
    void ruleRejectedByTheServiceReturns400Problem() throws Exception {
        when(profileService.createProfile(eq(USER_ID), any(NewProfile.class))).thenThrow(
                new BadRequestException("Profile Already Exists", "PROFILE_EXISTS", "You already have a profile."));

        postProfile(VALID_PROFILE)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Profile Already Exists"))
                .andExpect(jsonPath("$.code").value("PROFILE_EXISTS"));
    }

    @Test
    void createProfileWithoutATokenReturns401() throws Exception {
        mockMvc.perform(post("/profiles").contentType(MediaType.APPLICATION_JSON).content(VALID_PROFILE))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verifyNoInteractions(profileService);
    }

    @Test
    void createProfileWithAnInvalidTokenReturns401() throws Exception {
        mockMvc.perform(post("/profiles").header("Authorization", "Bearer not-a-jwt")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_PROFILE))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(profileService);
    }

    @Test
    void createProfileWithAnExpiredTokenReturns401() throws Exception {
        Instant expiry = Instant.now().minusSeconds(3600);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(devJwtProperties.issuer())
                .subject(USER_ID.toString())
                .issuedAt(expiry.minusSeconds(60))
                .expiresAt(expiry)
                .build();
        String expired = jwtEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        mockMvc.perform(post("/profiles").header("Authorization", "Bearer " + expired)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_PROFILE))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(profileService);
    }

    @Test
    void tooLongMediaUrlReturns400() throws Exception {
        String url = "https://example.com/" + "a".repeat(2049 - "https://example.com/".length());
        postProfile("""
                {"displayName":"Alex","primaryCategory":"Music","skillRole":"Guitarist",
                 "mediaUrls":["https://example.com/ok","%s"]}""".formatted(url))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString("mediaUrls[1] must be at most 2048 characters")));
        verifyNoInteractions(profileService);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"displayName\":\"Alex\",\"primaryCategory\":\"Music\",\"skillRole\":\"Guitarist\",\"mediaUrls\":{\"a\":1}}",
            "{\"displayName\":[\"Alex\"],\"primaryCategory\":\"Music\",\"skillRole\":\"Guitarist\"}",
            "[]"
    })
    void bodyOfTheWrongShapeReturns400(String body) throws Exception {
        postProfile(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(profileService);
    }

    @Test
    void createProfileWithAnEmptyBodyReturns400() throws Exception {
        postProfile("")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(profileService);
    }

    @Test
    void createProfileWithATokenWhoseSubjectIsNotAUuidReturns401() throws Exception {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(devJwtProperties.issuer())
                .subject("alex")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(600))
                .build();
        String token = jwtEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        mockMvc.perform(post("/profiles").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_PROFILE))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(profileService);
    }

    private ResultActions postProfile(String body) throws Exception {
        return mockMvc.perform(post("/profiles")
                .with(jwt().jwt(token -> token.subject(USER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
