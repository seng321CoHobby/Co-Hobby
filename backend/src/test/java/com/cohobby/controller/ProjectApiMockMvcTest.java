package com.cohobby.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cohobby.config.DevJwtConfig;
import com.cohobby.config.SecurityConfig;
import com.cohobby.domain.ProgressStage;
import com.cohobby.dto.NewProject;
import com.cohobby.dto.ProjectResponse;
import com.cohobby.error.ConflictException;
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

/** createProject and updateProjectProgress over HTTP: status codes and bodies from api/openapi.yaml. */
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

    // ---- updateProjectProgress: PATCH /projects/{projectId}/progress (US-06) ----

    @Test
    void nextStageReturns200WithTheProject() throws Exception {
        when(projectService.updateProgress(OWNER_ID, PROJECT_ID, ProgressStage.WEEK_1)).thenReturn(new ProjectResponse(
                PROJECT_ID, GROUP_ID, "First EP Recording", null, ProgressStage.WEEK_1, false));

        patchProgress(PROJECT_ID.toString(), "{\"progressStage\":\"WEEK_1\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PROJECT_ID.toString()))
                .andExpect(jsonPath("$.progressStage").value("WEEK_1"))
                .andExpect(jsonPath("$.isShared").value(false));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "{}                              | INVALID_INPUT",
            "{\"progressStage\":null}        | INVALID_INPUT",
            "{\"progressStage\":\"WEEK_3\"}  | MALFORMED_BODY",
            "{\"progressStage\":\"week_1\"}  | MALFORMED_BODY",
            "not json                        | MALFORMED_BODY"
    })
    void invalidStageReturns400(String body, String code) throws Exception {
        patchProgress(PROJECT_ID.toString(), body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value(code));
        verifyNoInteractions(projectService);
    }

    @Test
    void projectIdThatIsNotAUuidReturns400() throws Exception {
        patchProgress("not-a-uuid", "{\"progressStage\":\"WEEK_1\"}")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(projectService);
    }

    @Test
    void updateProgressWithoutATokenReturns401() throws Exception {
        mockMvc.perform(patch("/projects/" + PROJECT_ID + "/progress")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"progressStage\":\"WEEK_1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        verifyNoInteractions(projectService);
    }

    @Test
    void updateProgressWithAnInvalidTokenReturns401() throws Exception {
        mockMvc.perform(patch("/projects/" + PROJECT_ID + "/progress").header("Authorization", "Bearer not-a-jwt")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"progressStage\":\"WEEK_1\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
        verifyNoInteractions(projectService);
    }

    @Test
    void nonOwnerAdvancingReturns403() throws Exception {
        when(projectService.updateProgress(OWNER_ID, PROJECT_ID, ProgressStage.WEEK_1)).thenThrow(
                new ForbiddenException("Only the Project Owner of this group can advance the project progress stage."));

        patchProgress(PROJECT_ID.toString(), "{\"progressStage\":\"WEEK_1\"}")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void unknownProjectReturns404() throws Exception {
        when(projectService.updateProgress(OWNER_ID, PROJECT_ID, ProgressStage.WEEK_1)).thenThrow(
                new NotFoundException("Project " + PROJECT_ID + " does not exist."));

        patchProgress(PROJECT_ID.toString(), "{\"progressStage\":\"WEEK_1\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void skippedStageReturns409Problem() throws Exception {
        when(projectService.updateProgress(OWNER_ID, PROJECT_ID, ProgressStage.WEEK_2)).thenThrow(
                new ConflictException("Stage Skipped or Moved Backward", "STAGE_NOT_SEQUENTIAL",
                        "This project is in PLANNING; it can only advance to WEEK_1, not to WEEK_2."));

        patchProgress(PROJECT_ID.toString(), "{\"progressStage\":\"WEEK_2\"}")
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Stage Skipped or Moved Backward"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("STAGE_NOT_SEQUENTIAL"))
                .andExpect(jsonPath("$.detail").value(
                        "This project is in PLANNING; it can only advance to WEEK_1, not to WEEK_2."));
    }

    private ResultActions patchProgress(String projectId, String body) throws Exception {
        return mockMvc.perform(patch("/projects/" + projectId + "/progress")
                .with(jwt().jwt(token -> token.subject(OWNER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions postProject(String body) throws Exception {
        return mockMvc.perform(post("/projects")
                .with(jwt().jwt(token -> token.subject(OWNER_ID.toString())))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
