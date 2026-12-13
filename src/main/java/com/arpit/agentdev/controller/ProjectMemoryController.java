
package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.request.ProjectMemoryUpsertRequest;
import com.arpit.agentdev.dto.response.ProjectMemoryResponse;
import com.arpit.agentdev.model.enums.ProjectMemoryType;
import com.arpit.agentdev.service.ProjectMemoryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/memories")
public class ProjectMemoryController {

    private final ProjectMemoryService memoryService;

    public ProjectMemoryController(
            ProjectMemoryService memoryService
    ) {
        this.memoryService = memoryService;
    }

    // Create or update project memory
    @PutMapping
    public ResponseEntity<ProjectMemoryResponse> upsertMemory(
            @PathVariable UUID projectId,
            @Valid @RequestBody ProjectMemoryUpsertRequest request
    ) {

        ProjectMemoryResponse response =
                memoryService.upsertMemory(projectId, request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    // Get all project memories
    @GetMapping
    public ResponseEntity<List<ProjectMemoryResponse>> getProjectMemories(
            @PathVariable UUID projectId
    ) {

        return ResponseEntity.ok(
                memoryService.getProjectMemories(projectId)
        );
    }

    // Get memory by type
    @GetMapping("/{memoryType}")
    public ResponseEntity<ProjectMemoryResponse> getMemoryByType(
            @PathVariable UUID projectId,
            @PathVariable ProjectMemoryType memoryType
    ) {

        return ResponseEntity.ok(
                memoryService.getMemoryByType(
                        projectId,
                        memoryType
                )
        );
    }
}
