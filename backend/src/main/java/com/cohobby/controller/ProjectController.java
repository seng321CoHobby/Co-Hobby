package com.cohobby.controller;

import com.cohobby.dto.NewProject;
import com.cohobby.dto.ProgressUpdateRequest;
import com.cohobby.dto.ProjectResponse;
import com.cohobby.service.ProjectService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * createProject: POST /api/v1/projects; updateProjectProgress: PATCH /api/v1/projects/{projectId}/progress.
 * Both need a Bearer JWT.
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
}
