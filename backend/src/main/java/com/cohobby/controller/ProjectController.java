package com.cohobby.controller;

import com.cohobby.dto.NewProject;
import com.cohobby.dto.ProgressUpdateRequest;
import com.cohobby.dto.ProjectResponse;
import com.cohobby.error.BadRequestException;
import com.cohobby.service.ProjectService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * createProject: POST /api/v1/projects; updateProjectProgress: PATCH /api/v1/projects/{projectId}/progress;
 * shareProject: POST /api/v1/projects/{projectId}/share. These three need a Bearer JWT.
 * getSharedProjectsFeed: GET /api/v1/feed/projects is public.
 */
@RestController
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping("/projects")
    public ResponseEntity<ProjectResponse> createProject(@AuthenticationPrincipal Jwt jwt,
                                                        @Valid @RequestBody NewProject body) {
        UUID callerId = UUID.fromString(jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(callerId, body));
    }

    @PatchMapping("/projects/{projectId}/progress")
    public ProjectResponse updateProjectProgress(@AuthenticationPrincipal Jwt jwt,
                                                 @PathVariable UUID projectId,
                                                 @Valid @RequestBody ProgressUpdateRequest body) {
        UUID callerId = UUID.fromString(jwt.getSubject());
        return projectService.updateProgress(callerId, projectId, body.progressStage());
    }

    /** No request body: the project is identified by the path alone. */
    @PostMapping("/projects/{projectId}/share")
    public ProjectResponse shareProject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID projectId) {
        UUID callerId = UUID.fromString(jwt.getSubject());
        return projectService.shareProject(callerId, projectId);
    }

    /**
     * The operation defines no parameters, so a request that sends any is invalid (400). The detail
     * does not repeat the parameter names, as they come from the caller.
     */
    @GetMapping("/feed/projects")
    public List<ProjectResponse> getSharedProjectsFeed(@RequestParam MultiValueMap<String, String> query) {
        if (!query.isEmpty()) {
            throw new BadRequestException("The feed takes no query parameters.");
        }
        return projectService.getSharedProjectsFeed();
    }
}
