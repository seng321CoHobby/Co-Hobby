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
import com.cohobby.domain.MemberRole;
import com.cohobby.dto.GroupListingResponse;
import com.cohobby.dto.GroupMemberResponse;
import com.cohobby.dto.NewGroupListing;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.GroupMembershipService;
import com.cohobby.service.GroupService;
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

/** createGroup over HTTP: status codes and bodies from api/openapi.yaml. */
@WebMvcTest(GroupController.class)
@Import({SecurityConfig.class, DevJwtConfig.class, ProblemWriter.class})
@ActiveProfiles("dev")
class GroupApiMockMvcTest {

    private static final UUID CREATOR_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
    private static final UUID GROUP_ID = UUID.fromString("b3c2a1d0-1111-4c3b-9a5e-0123456789ab");

    private static final String VALID_GROUP = """
            {"groupName":"Ankara Indie Collective","category":"Music","creatorSkillRole":"Guitarist",
             "neededRoles":["Drummer","Vocalist"]}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private GroupMembershipService membershipService;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private DevJwtProperties devJwtProperties;

    // ---- listAvailableGroups: GET /groups (US-03), public ----

    @Test
    void searchReturns200WithMatchingGroupsWithoutAToken() throws Exception {
        when(groupService.listAvailableGroups("Music", "Drummer")).thenReturn(List.of(
                new GroupListingResponse(GROUP_ID, "Ankara Indie Collective", "Weekend jams.", "Music", "Guitarist",
                        List.of("Drummer", "Vocalist"),
                        List.of(new GroupMemberResponse(CREATOR_ID, MemberRole.OWNER, "Guitarist")))));

        mockMvc.perform(get("/groups").param("category", "Music").param("seekingRole", "Drummer"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(GROUP_ID.toString()))
                .andExpect(jsonPath("$[0].groupName").value("Ankara Indie Collective"))
                .andExpect(jsonPath("$[0].neededRoles[0]").value("Drummer"))
                .andExpect(jsonPath("$[0].members[0].memberRole").value("OWNER"));
    }

    @Test
    void searchWithNoMatchReturns200WithAnEmptyList() throws Exception {
        when(groupService.listAvailableGroups("Short Film", null)).thenReturn(List.of());

        mockMvc.perform(get("/groups").param("category", "Short Film"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void searchWithoutACategoryReturns400Problem() throws Exception {
        mockMvc.perform(get("/groups").param("seekingRole", "Drummer"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value("Required query parameter category is missing."));
        verifyNoInteractions(groupService);
    }

    @Test
    void searchWithAnUnknownCategoryReturns400Problem() throws Exception {
        when(groupService.listAvailableGroups("Painting", null))
                .thenThrow(new BadRequestException("category Painting is not a known category."));

        mockMvc.perform(get("/groups").param("category", "Painting"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value("category Painting is not a known category."));
    }

    @Test
    void validGroupReturns201WithTheCreatorAsOwner() throws Exception {
        when(groupService.createGroup(eq(CREATOR_ID), any(NewGroupListing.class))).thenReturn(
                new GroupListingResponse(GROUP_ID, "Ankara Indie Collective", null, "Music", "Guitarist",
                        List.of("Drummer", "Vocalist"),
                        List.of(new GroupMemberResponse(CREATOR_ID, MemberRole.OWNER, "Guitarist"))));

        postGroup(VALID_GROUP)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(GROUP_ID.toString()))
                .andExpect(jsonPath("$.groupName").value("Ankara Indie Collective"))
                .andExpect(jsonPath("$.description").doesNotExist())
                .andExpect(jsonPath("$.category").value("Music"))
                .andExpect(jsonPath("$.creatorSkillRole").value("Guitarist"))
                .andExpect(jsonPath("$.neededRoles[1]").value("Vocalist"))
                .andExpect(jsonPath("$.members[0].userId").value(CREATOR_ID.toString()))
                .andExpect(jsonPath("$.members[0].memberRole").value("OWNER"))
                .andExpect(jsonPath("$.members[0].skillRole").value("Guitarist"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "{\"category\":\"Music\",\"creatorSkillRole\":\"Guitarist\",\"neededRoles\":[\"Drummer\"]}  | groupName is required",
            "{\"groupName\":\"Band\",\"creatorSkillRole\":\"Guitarist\",\"neededRoles\":[\"Drummer\"]}  | category is required",
            "{\"groupName\":\"Band\",\"category\":\"Music\",\"neededRoles\":[\"Drummer\"]}              | creatorSkillRole is required",
            "{\"groupName\":\"Band\",\"category\":\"Music\",\"creatorSkillRole\":\"Guitarist\"}         | neededRoles must contain at least one role",
            "{\"groupName\":\"Band\",\"category\":\"Music\",\"creatorSkillRole\":\"Guitarist\",\"neededRoles\":[]}      | neededRoles must contain at least one role",
            "{\"groupName\":\"Band\",\"category\":\"Music\",\"creatorSkillRole\":\"Guitarist\",\"neededRoles\":[\" \"]} | neededRoles[0] must not be blank",
            "{\"groupName\":\" \",\"category\":\"Music\",\"creatorSkillRole\":\"Guitarist\",\"neededRoles\":[\"Drummer\"]} | groupName is required"
    })
    void invalidPayloadReturns400(String body, String message) throws Exception {
        postGroup(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString(message)));
        verifyNoInteractions(groupService);
    }

    @ParameterizedTest
    @CsvSource({"groupName, 121", "description, 2001"})
    void tooLongTextReturns400(String field, int length) throws Exception {
        String groupName = field.equals("groupName") ? "a".repeat(length) : "Band";
        String description = field.equals("description") ? "a".repeat(length) : "";

        postGroup("""
                {"groupName":"%s","description":"%s","category":"Music","creatorSkillRole":"Guitarist",
                 "neededRoles":["Drummer"]}""".formatted(groupName, description))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString(field + " must be at most")));
        verifyNoInteractions(groupService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"neededRoles\":\"Drummer\"", "\"neededRoles\":{}"})
    void neededRolesThatIsNotAListReturns400(String neededRoles) throws Exception {
        postGroup("""
                {"groupName":"Band","category":"Music","creatorSkillRole":"Guitarist",%s}""".formatted(neededRoles))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(groupService);
    }

    @Test
    void bodyThatIsNotJsonReturns400() throws Exception {
        postGroup("not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_BODY"));
        verifyNoInteractions(groupService);
    }

    @Test
    void ruleRejectedByTheServiceReturns400Problem() throws Exception {
        when(groupService.createGroup(eq(CREATOR_ID), any(NewGroupListing.class))).thenThrow(
                new BadRequestException("neededRoles: Editor is not a role of the category Music."));

        postGroup(VALID_GROUP)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Invalid Request"))
                .andExpect(jsonPath("$.detail").value("neededRoles: Editor is not a role of the category Music."));
    }

    @Test
    void createGroupWithoutATokenReturns401() throws Exception {
        mockMvc.perform(post("/groups").contentType(MediaType.APPLICATION_JSON).content(VALID_GROUP))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verifyNoInteractions(groupService);
    }

    @Test
    void createGroupWithAnInvalidTokenReturns401() throws Exception {
        mockMvc.perform(post("/groups").header("Authorization", "Bearer not-a-jwt")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_GROUP))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(groupService);
    }

    @Test
    void createGroupWithAnExpiredTokenReturns401() throws Exception {
        Instant expiry = Instant.now().minusSeconds(3600);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(devJwtProperties.issuer())
                .subject(CREATOR_ID.toString())
                .issuedAt(expiry.minusSeconds(60))
                .expiresAt(expiry)
                .build();
        String expired = jwtEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        mockMvc.perform(post("/groups").header("Authorization", "Bearer " + expired)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_GROUP))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(groupService);
    }

    @Test
    void tokenWhoseSubjectIsNotAUuidReturns401() throws Exception {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(devJwtProperties.issuer())
                .subject("alice")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .build();
        String token = jwtEncoder
                .encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();

        mockMvc.perform(post("/groups").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_GROUP))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(groupService);
    }

    private ResultActions postGroup(String body) throws Exception {
        return mockMvc.perform(post("/groups")
                .with(jwt().jwt(token -> token.subject(CREATOR_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
