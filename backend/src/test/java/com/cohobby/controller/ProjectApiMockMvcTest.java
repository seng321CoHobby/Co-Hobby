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
import com.cohobby.domain.ProgressStage;
import com.cohobby.dto.NewProject;
import com.cohobby.dto.ProjectResponse;
import com.cohobby.error.ForbiddenException;
import com.cohobby.error.NotFoundException;
import com.cohobby.error.ProblemWriter;
import com.cohobby.service.ProjectService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** createProject over HTTP: status codes and bodies from api/openapi.yaml. */
@WebMvcTest(ProjectController.class)
@Import({SecurityConfig.class, DevJwtConfig.class, ProblemWriter.class})
@ActiveProfiles("dev")
class ProjectApiMockMvcTest {

    private static final UUID OWNER_ID = UUID.fromString("3fa85f64-5717-4562-b3fc-2c963f66afa6");
    private static final UUID GROUP_ID = UUID.fromString("b3c2a1d0-1111-4c3b-9a5e-0123456789ab");
    private static final UUID PROJECT_ID = UUID.fromString("9b2f6c1e-2222-4d3c-8a7b-0123456789cd");

    private static final String VALID_PROJECT = """
            {"groupId":"%s","title":"First EP Recording","description":"Four tracks."}""".formatted(GROUP_ID);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void validProjectReturns201InPlanning() throws Exception {
        when(projectService.createProject(eq(OWNER_ID), any(NewProject.class))).thenReturn(new ProjectResponse(
                PROJECT_ID, GROUP_ID, "First EP Recording", "Four tracks.", ProgressStage.PLANNING, false));

        postProject(VALID_PROJECT)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(PROJECT_ID.toString()))
                .andExpect(jsonPath("$.groupId").value(GROUP_ID.toString()))
                .andExpect(jsonPath("$.title").value("First EP Recording"))
                .andExpect(jsonPath("$.description").value("Four tracks."))
                .andExpect(jsonPath("$.progressStage").value("PLANNING"))
                .andExpect(jsonPath("$.isShared").value(false))
                .andExpect(jsonPath("$.shared").doesNotExist());
    }

    @Test
    void missingDescriptionIsLeftOutOfTheResponse() throws Exception {
        when(projectService.createProject(eq(OWNER_ID), any(NewProject.class))).thenReturn(new ProjectResponse(
                PROJECT_ID, GROUP_ID, "EP", null, ProgressStage.PLANNING, false));

        postProject("""
                {"groupId":"%s","title":"EP"}""".formatted(GROUP_ID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.description").doesNotExist());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "{\"title\":\"EP\"}                                                      | groupId is required",
            "{\"groupId\":\"b3c2a1d0-1111-4c3b-9a5e-0123456789ab\"}                  | title is required",
            "{\"groupId\":\"b3c2a1d0-1111-4c3b-9a5e-0123456789ab\",\"title\":\" \"}  | title is required"
    })
    void invalidPayloadReturns400(String body, String message) throws Exception {
        postProject(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.detail").value(containsString(message)));
        verifyNoInteractions(projectService);
    }

    @ParameterizedTest
    @CsvSource({"title, 161", "description, 2001"})
    void tooLongTextReturns400(String field, int length) throws Exception {
        String title = field.equals("title") ? "a".repeat(length) : "EP";
        String description = field.equals("description") ? "a".repeat(length) : "";

        postProject("""
                {"groupId":"%s","title":"%s","description":"%s"}""".formatted(GROUP_ID, title, description))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString(field + " must be at most")));
        verifyNoInteractions(projectService);
    }

    @Test
    void groupIdThatIsNotAUuidReturns400() throws Exception {
        postProject("""
                {"groupId":"not-a-uuid","title":"EP"}""")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(projectService);
    }

    @Test
    void createProjectWithoutATokenReturns401() throws Exception {
        mockMvc.perform(post("/projects").contentType(MediaType.APPLICATION_JSON).content(VALID_PROJECT))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verifyNoInteractions(projectService);
    }

    @Test
    void createProjectWithAnInvalidTokenReturns401() throws Exception {
        mockMvc.perform(post("/projects").header("Authorization", "Bearer not-a-jwt")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_PROJECT))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(projectService);
    }

    @Test
    void callerWhoIsNotTheOwnerReturns403() throws Exception {
        when(projectService.createProject(eq(OWNER_ID), any(NewProject.class))).thenThrow(
                new ForbiddenException("Only the Project Owner of this group can create a project."));

        postProject(VALID_PROJECT)
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.detail").value("Only the Project Owner of this group can create a project."));
    }

    @Test
    void unknownGroupReturns404() throws Exception {
        when(projectService.createProject(eq(OWNER_ID), any(NewProject.class))).thenThrow(
                new NotFoundException("Group " + GROUP_ID + " does not exist."));

        postProject(VALID_PROJECT)
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    private ResultActions postProject(String body) throws Exception {
        return mockMvc.perform(post("/projects")
                .with(jwt().jwt(token -> token.subject(OWNER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
