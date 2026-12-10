
package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.request.RequirementAnswerRequest;
import com.arpit.agentdev.dto.request.RequirementStartRequest;
import com.arpit.agentdev.dto.response.RequirementAnalysisResponse;
import com.arpit.agentdev.dto.response.RequirementSessionResponse;
import com.arpit.agentdev.model.enums.RequirementStatus;
import com.arpit.agentdev.service.RequirementAnalysisService;
import com.arpit.agentdev.service.RequirementService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/requirements")
public class RequirementController {

    private final RequirementAnalysisService requirementAnalysisService;
    private final RequirementService requirementService;

    // Constructor injection
    public RequirementController(
            RequirementAnalysisService requirementAnalysisService,
            RequirementService requirementService) {

        this.requirementAnalysisService = requirementAnalysisService;
        this.requirementService = requirementService;
    }

    // 1. Start requirement analysis
    @PostMapping("/analyze")
    public RequirementAnalysisResponse startAnalysis(
            @Valid @RequestBody RequirementStartRequest request) {

        return requirementAnalysisService.startAnalysis(request);
    }

    // 2. Submit answers to clarification questions
    @PostMapping("/{sessionId}/answers")
    public RequirementAnalysisResponse submitAnswer(
            @PathVariable UUID sessionId,
            @Valid @RequestBody RequirementAnswerRequest request) {

        return requirementAnalysisService.processAnswer(sessionId, request);
    }

    // 3. Retrieve a requirement session
    @GetMapping("/{sessionId}")
    public RequirementSessionResponse getSession(
            @PathVariable UUID sessionId) {

        return requirementService.getSession(sessionId);
    }

    // 4. Retrieve the latest requirement session for a conversation
    @GetMapping("/conversation/{conversationId}")
    public RequirementSessionResponse getLatestSession(
            @PathVariable UUID conversationId) {

        return requirementService.getLatestSession(conversationId);
    }

    // 5. Approve finalized requirements
    @PostMapping("/{sessionId}/approve")
    public RequirementSessionResponse approveRequirements(
            @PathVariable UUID sessionId) {

        RequirementSessionResponse session =
                requirementService.getSession(sessionId);

        if (session.status() != RequirementStatus.AWAITING_APPROVAL) {
            throw new IllegalStateException(
                    "Requirements cannot be approved in their current state."
            );
        }

        return requirementService.updateStatus(
                sessionId,
                RequirementStatus.APPROVED
        );
    }

    // 6. Reject finalized requirements
    @PostMapping("/{sessionId}/reject")
    public RequirementSessionResponse rejectRequirements(
            @PathVariable UUID sessionId) {

        RequirementSessionResponse session =
                requirementService.getSession(sessionId);

        if (session.status() != RequirementStatus.AWAITING_APPROVAL) {
            throw new IllegalStateException(
                    "Requirements cannot be rejected in their current state."
            );
        }

        return requirementService.updateStatus(
                sessionId,
                RequirementStatus.REJECTED
        );
    }
}
