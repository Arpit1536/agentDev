
package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.request.ProjectContextCreateRequest;
import com.arpit.agentdev.dto.response.ProjectContextResponse;
import com.arpit.agentdev.model.enums.ProjectContextType;
import com.arpit.agentdev.service.ProjectContextService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/contexts")
public class ProjectContextController {

    private final ProjectContextService contextService;

    public ProjectContextController(
            ProjectContextService contextService
    ) {
        this.contextService = contextService;
    }

    // Add project context
    @PostMapping
    public ResponseEntity<ProjectContextResponse> createContext(
            @PathVariable UUID projectId,
            @Valid @RequestBody ProjectContextCreateRequest request
    ) {

        ProjectContextResponse response =
                contextService.createContext(projectId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get all active project contexts
    @GetMapping
    public ResponseEntity<List<ProjectContextResponse>> getContexts(
            @PathVariable UUID projectId
    ) {

        return ResponseEntity.ok(
                contextService.getProjectContexts(projectId)
        );
    }

    // Get context by ID
    @GetMapping("/{contextId}")
    public ResponseEntity<ProjectContextResponse> getContext(
            @PathVariable UUID projectId,
            @PathVariable UUID contextId
    ) {

        return ResponseEntity.ok(
                contextService.getContext(projectId, contextId)
        );
    }

    // Get contexts by type
    @GetMapping("/type/{contextType}")
    public ResponseEntity<List<ProjectContextResponse>> getContextByType(
            @PathVariable UUID projectId,
            @PathVariable ProjectContextType contextType
    ) {

        return ResponseEntity.ok(
                contextService.getContextByType(
                        projectId,
                        contextType
                )
        );
    }

    // Deactivate context
    @PatchMapping("/{contextId}/deactivate")
    public ResponseEntity<ProjectContextResponse> deactivateContext(
            @PathVariable UUID projectId,
            @PathVariable UUID contextId
    ) {

        return ResponseEntity.ok(
                contextService.deactivateContext(
                        projectId,
                        contextId
                )
        );
    }
}
