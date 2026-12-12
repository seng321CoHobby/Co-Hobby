package com.cohobby.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.config.DevJwtConfig;
import com.cohobby.config.SecurityConfig;
import com.cohobby.domain.MemberRole;
import com.cohobby.dto.AddMemberRequest;
import com.cohobby.dto.GroupListingResponse;
import com.cohobby.dto.GroupMemberResponse;
import com.cohobby.error.ApiException;
import com.cohobby.error.BadRequestException;
import com.cohobby.error.ConflictException;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.GroupMembershipService;
import com.cohobby.service.GroupService;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** addGroupMember over HTTP: status codes and bodies from api/openapi.yaml. */
@WebMvcTest(GroupController.class)
@Import({SecurityConfig.class, DevJwtConfig.class, ProblemWriter.class})
@ActiveProfiles("dev")
class GroupMemberApiMockMvcTest {

    private static final UUID OWNER_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
    private static final UUID USER_ID = UUID.fromString("7c9e6679-7425-40de-944b-e07fc1f90ae7");
    private static final UUID GROUP_ID = UUID.fromString("b3c2a1d0-1111-4c3b-9a5e-0123456789ab");
    private static final String MEMBERS_URL = "/groups/" + GROUP_ID + "/members";
    private static final String VALID_BODY = """
            {"userId":"%s","skillRole":"Drummer"}""".formatted(USER_ID);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GroupService groupService;

    @MockitoBean
    private GroupMembershipService membershipService;

    @Test
    void ownerAddingAMemberReturns200WithTheUpdatedGroup() throws Exception {
        when(membershipService.addMember(eq(OWNER_ID), eq(GROUP_ID), eq(new AddMemberRequest(USER_ID, "Drummer"))))
                .thenReturn(new GroupListingResponse(GROUP_ID, "Ankara Indie Collective", null, "Music",
                        "Guitarist", List.of("Vocalist"), List.of(
                                new GroupMemberResponse(OWNER_ID, MemberRole.OWNER, "Guitarist"),
                                new GroupMemberResponse(USER_ID, MemberRole.MEMBER, "Drummer"))));

        addMember(MEMBERS_URL, VALID_BODY)
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(GROUP_ID.toString()))
                .andExpect(jsonPath("$.neededRoles.length()").value(1))
                .andExpect(jsonPath("$.neededRoles[0]").value("Vocalist"))
                .andExpect(jsonPath("$.members[1].userId").value(USER_ID.toString()))
                .andExpect(jsonPath("$.members[1].memberRole").value("MEMBER"))
                .andExpect(jsonPath("$.members[1].skillRole").value("Drummer"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "{\"skillRole\":\"Drummer\"}                                          | userId is required",
            "{\"userId\":\"7c9e6679-7425-40de-944b-e07fc1f90ae7\"}                | skillRole is required",
            "{\"userId\":\"7c9e6679-7425-40de-944b-e07fc1f90ae7\",\"skillRole\":\" \"} | skillRole is required"
    })
    void missingFieldReturns400(String body, String message) throws Exception {
        addMember(MEMBERS_URL, body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString(message)));
        verifyNoInteractions(membershipService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"userId\":\"not-a-uuid\",\"skillRole\":\"Drummer\"}", "not json", ""})
    void userIdThatIsNotAUuidOrABrokenBodyReturns400(String body) throws Exception {
        addMember(MEMBERS_URL, body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(membershipService);
    }

    @Test
    void groupIdThatIsNotAUuidReturns400() throws Exception {
        addMember("/groups/not-a-uuid/members", VALID_BODY)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value("Parameter groupId has an invalid value."));
        verifyNoInteractions(membershipService);
    }

    @Test
    void roleTheGroupDoesNotNeedReturns400() throws Exception {
        serviceThrows(new BadRequestException("skillRole Bassist is not a needed role of this group."));

        addMember(MEMBERS_URL, VALID_BODY)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    void missingTokenReturns401() throws Exception {
        mockMvc.perform(post(MEMBERS_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verifyNoInteractions(membershipService);
    }

    @Test
    void invalidTokenReturns401() throws Exception {
        mockMvc.perform(post(MEMBERS_URL).header("Authorization", "Bearer not-a-jwt")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(membershipService);
    }

    @Test
    void nonOwnerReturns403() throws Exception {
        serviceThrows(new ForbiddenException("Only the Project Owner of this group can add members."));

        addMember(MEMBERS_URL, VALID_BODY)
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void unknownGroupOrUserReturns404() throws Exception {
        serviceThrows(new NotFoundException("Group " + GROUP_ID + " does not exist."));

        addMember(MEMBERS_URL, VALID_BODY)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void filledRoleReturns409RoleSlotFull() throws Exception {
        serviceThrows(new ConflictException("Role Vacancy Full", "ROLE_SLOT_FULL",
                "The Drummer vacancy has already been filled."));

        addMember(MEMBERS_URL, VALID_BODY)
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Role Vacancy Full"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("ROLE_SLOT_FULL"))
                .andExpect(jsonPath("$.detail").value("The Drummer vacancy has already been filled."));
    }

    @Test
    void duplicateMemberReturns409() throws Exception {
        serviceThrows(new ConflictException("Already a Member", "ALREADY_MEMBER",
                "This user is already a member of the group."));

        addMember(MEMBERS_URL, VALID_BODY)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_MEMBER"));
    }

    private void serviceThrows(ApiException ex) {
        when(membershipService.addMember(eq(OWNER_ID), eq(GROUP_ID), any(AddMemberRequest.class))).thenThrow(ex);
    }

    private ResultActions addMember(String url, String body) throws Exception {
        return mockMvc.perform(post(url)
                .with(jwt().jwt(token -> token.subject(OWNER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
