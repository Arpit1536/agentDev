
package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.request.ProjectCreateRequest;
import com.arpit.agentdev.dto.response.ProjectResponse;
import com.arpit.agentdev.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // Create a project
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectCreateRequest request
    ) {

        ProjectResponse response =
                projectService.createProject(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all active projects
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getActiveProjects() {

        return ResponseEntity.ok(
                projectService.getActiveProjects()
        );
    }

    // Get project by ID
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProject(
            @PathVariable UUID projectId
    ) {

        return ResponseEntity.ok(
                projectService.getProject(projectId)
        );
    }

    // Archive a project
    @PatchMapping("/{projectId}/archive")
    public ResponseEntity<ProjectResponse> archiveProject(
            @PathVariable UUID projectId
    ) {

        return ResponseEntity.ok(
                projectService.archiveProject(projectId)
        );
    }
}
