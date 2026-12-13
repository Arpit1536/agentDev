package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.request.SemanticSearchRequest;
import com.arpit.agentdev.dto.response.SemanticSearchResponse;
import com.arpit.agentdev.service.SemanticContextService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class SemanticContextController {

    private final SemanticContextService semanticContextService;

    public SemanticContextController(
            SemanticContextService semanticContextService
    ) {
        this.semanticContextService = semanticContextService;
    }

    // Index project context and memories
    @PostMapping("/{projectId}/contexts/index")
    public ResponseEntity<Map<String, Object>> indexProject(
            @PathVariable UUID projectId
    ) {

        int indexedCount =
                semanticContextService.indexProject(projectId);

        return ResponseEntity.ok(
                Map.of(
                        "projectId", projectId,
                        "indexedDocuments", indexedCount,
                        "message", "Project context indexed successfully"
                )
        );
    }

    // Semantic search
    @PostMapping("/{projectId}/context-search")
    public ResponseEntity<SemanticSearchResponse> searchProjectContext(
            @PathVariable UUID projectId,
            @Valid @RequestBody SemanticSearchRequest request
    ) {

        SemanticSearchResponse response =
                semanticContextService.searchProjectContext(
                        projectId,
                        request
                );

        return ResponseEntity.ok(response);
    }
}