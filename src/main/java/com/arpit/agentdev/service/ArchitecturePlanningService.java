
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ChatRequest;
import com.arpit.agentdev.dto.response.ChatResponse;
import com.arpit.agentdev.dto.response.ArchitecturePlanResponse;

import com.arpit.agentdev.model.entity.ArchitecturePlan;
import com.arpit.agentdev.model.entity.Conversation;
import com.arpit.agentdev.model.enums.AiTaskType;
import com.arpit.agentdev.model.enums.ArchitecturePlanStatus;
import com.arpit.agentdev.model.enums.RequirementStatus;

import com.arpit.agentdev.repository.ArchitecturePlanRepository;
import com.arpit.agentdev.repository.ConversationRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ArchitecturePlanningService {

    private static final Logger log =
            LoggerFactory.getLogger(ArchitecturePlanningService.class);

    private final AiService aiService;
    private final RequirementService requirementService;
    private final ArchitecturePlanRepository architecturePlanRepository;
    private final ConversationRepository conversationRepository;
    private final ObjectMapper objectMapper;

    // Constructor injection
    public ArchitecturePlanningService(
            AiService aiService,
            RequirementService requirementService,
            ArchitecturePlanRepository architecturePlanRepository,
            ConversationRepository conversationRepository,
            ObjectMapper objectMapper) {

        this.aiService = aiService;
        this.requirementService = requirementService;
        this.architecturePlanRepository = architecturePlanRepository;
        this.conversationRepository = conversationRepository;
        this.objectMapper = objectMapper;
    }

    // Generate architecture plan from approved requirements
    public ArchitecturePlanResponse generateArchitecturePlan(
            UUID requirementSessionId) {

        log.info(
                "Starting architecture planning for requirement session: {}",
                requirementSessionId
        );

        // Step 1: Retrieve the requirement session
        var requirementSession =
                requirementService.getSession(requirementSessionId);

        // Step 2: Ensure requirements have been approved
        if (requirementSession.status() != RequirementStatus.APPROVED) {

            throw new IllegalStateException(
                    "Architecture planning can only start after requirements are approved."
            );
        }

        // Step 3: Retrieve finalized requirements
        String finalizedRequirements =
                requirementSession.finalizedRequirements();

        if (finalizedRequirements == null
                || finalizedRequirements.isBlank()) {

            throw new IllegalStateException(
                    "Finalized requirements are missing."
            );
        }

        // Step 4: Retrieve project ID through the conversation
        UUID conversationId = requirementSession.conversationId();

        Conversation conversation =
                conversationRepository.findById(conversationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Conversation not found: " + conversationId
                                )
                        );

        UUID projectId = conversation.getProjectId();

        log.info(
                "Associated project ID for architecture planning: {}",
                projectId
        );

        // Step 5: Build architecture planning prompt
        String architecturePrompt =
                buildArchitecturePrompt(finalizedRequirements);

        // Step 6: Create AI request
        ChatRequest chatRequest = new ChatRequest(
                architecturePrompt,
                AiTaskType.ARCHITECTURE_PLANNING,
                null,       // Preserve clean conversation isolation
                projectId   // Pass project context separately
        );

        // Step 7: Generate architecture using existing AI service
        ChatResponse chatResponse =
                aiService.generateResponse(chatRequest);

        // Step 8: Parse AI-generated JSON
        JsonNode architectureNode;

        try {

            String cleanedResponse =
                    cleanJson(chatResponse.response());

            architectureNode =
                    objectMapper.readTree(cleanedResponse);

            if (architectureNode == null
                    || !architectureNode.isObject()
                    || architectureNode.isEmpty()) {

                throw new IllegalStateException(
                        "AI returned an empty or invalid architecture document."
                );
            }

        } catch (Exception exception) {

            log.error(
                    "Failed to parse architecture planning response",
                    exception
            );

            throw new IllegalStateException(
                    "AI returned an invalid architecture planning response.",
                    exception
            );
        }

        // Step 9: Convert architecture JSON into a string
        String architectureContent =
                architectureNode.toString();

        // Step 10: Create architecture plan entity
        ArchitecturePlan architecturePlan =
                new ArchitecturePlan(requirementSessionId);

        architecturePlan.setArchitectureContent(
                architectureContent
        );

        architecturePlan.setStatus(
                ArchitecturePlanStatus.GENERATED
        );

        // Step 11: Save architecture plan
        ArchitecturePlan savedPlan =
                architecturePlanRepository.save(architecturePlan);

        log.info(
                "Architecture plan generated successfully. Plan ID: {}",
                savedPlan.getId()
        );

        // Step 12: Return response DTO
        return mapToResponse(savedPlan);
    }

    // Build structured architecture planning prompt
    private String buildArchitecturePrompt(
            String finalizedRequirements) {

        return """
                You are AgentDev's Senior Software Architect.

                Your task is to convert the approved software requirements
                into a complete, practical and production-ready
                technical architecture.

                APPROVED REQUIREMENTS:

                %s

                IMPORTANT OUTPUT INSTRUCTIONS:

                Return ONLY valid JSON.
                Do not use Markdown code blocks.
                Do not include explanations outside the JSON.

                Use exactly this JSON structure:

                {
                    "projectOverview": "...",
                    "technologyStack": {
                        "frontend": "...",
                        "backend": "...",
                        "database": "...",
                        "authentication": "...",
                        "deployment": []
                    },
                    "systemArchitecture": {
                        "architectureStyle": "...",
                        "components": [],
                        "componentResponsibilities": []
                    },
                    "databaseDesign": {
                        "entities": [],
                        "relationships": []
                    },
                    "apiDesign": [
                        {
                            "name": "...",
                            "method": "...",
                            "endpoint": "...",
                            "description": "..."
                        }
                    ],
                    "securityDesign": [],
                    "dataFlow": [],
                    "scalabilityAndPerformance": [],
                    "infrastructureRequirements": [],
                    "technicalDecisions": []
                }

                RULES:

                1. Base the architecture on the approved requirements.
                2. Do not invent unnecessary features.
                3. Recommend technologies that are practical and
                   compatible with each other.
                4. Explain the responsibility of each major component.
                5. Include database entities and their relationships.
                6. Specify API endpoints with HTTP methods.
                7. Consider authentication, authorization,
                   validation and secure data handling.
                8. Consider performance, scalability and maintainability.
                9. Prefer a modular monolith unless the requirements
                   genuinely justify a distributed architecture.
                10. Respect the project's stated technical constraints
                    and budget.
                11. Use arrays for all fields specified as arrays.
                12. Return all fields in the specified JSON structure.
                """.formatted(finalizedRequirements);
    }

    // Remove Markdown code fences if the model includes them
    private String cleanJson(String response) {

        if (response == null || response.isBlank()) {
            throw new IllegalStateException(
                    "AI returned an empty response."
            );
        }

        String cleaned = response.trim();

        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }

        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(
                    0,
                    cleaned.length() - 3
            );
        }

        return cleaned.trim();
    }

    // Convert entity into response DTO
    private ArchitecturePlanResponse mapToResponse(
            ArchitecturePlan architecturePlan) {

        return new ArchitecturePlanResponse(
                architecturePlan.getId(),
                architecturePlan.getRequirementSessionId(),
                architecturePlan.getArchitectureContent(),
                architecturePlan.getStatus(),
                architecturePlan.getCreatedAt(),
                architecturePlan.getUpdatedAt()
        );
    }

    // Retrieve architecture plan by ID
    public ArchitecturePlanResponse getArchitecturePlan(UUID planId) {

        ArchitecturePlan architecturePlan =
                architecturePlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Architecture plan not found: " + planId
                                )
                        );

        return mapToResponse(architecturePlan);
    }

    // Retrieve latest architecture plan for a requirement session
    public ArchitecturePlanResponse getLatestArchitecturePlan(
            UUID requirementSessionId) {

        ArchitecturePlan architecturePlan =
                architecturePlanRepository
                        .findFirstByRequirementSessionIdOrderByCreatedAtDesc(
                                requirementSessionId
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "No architecture plan found for requirement session: "
                                                + requirementSessionId
                                )
                        );

        return mapToResponse(architecturePlan);
    }

    // Approve generated architecture plan
    public ArchitecturePlanResponse approveArchitecturePlan(UUID planId) {

        ArchitecturePlan architecturePlan =
                architecturePlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Architecture plan not found: " + planId
                                )
                        );

        if (architecturePlan.getStatus() != ArchitecturePlanStatus.GENERATED) {
            throw new IllegalStateException(
                    "Only generated architecture plans can be approved."
            );
        }

        architecturePlan.setStatus(ArchitecturePlanStatus.APPROVED);

        ArchitecturePlan savedPlan =
                architecturePlanRepository.save(architecturePlan);

        log.info("Architecture plan approved: {}", savedPlan.getId());

        return mapToResponse(savedPlan);
    }

    // Reject generated architecture plan
    public ArchitecturePlanResponse rejectArchitecturePlan(UUID planId) {

        ArchitecturePlan architecturePlan =
                architecturePlanRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Architecture plan not found: " + planId
                                )
                        );

        if (architecturePlan.getStatus() != ArchitecturePlanStatus.GENERATED) {
            throw new IllegalStateException(
                    "Only generated architecture plans can be rejected."
            );
        }

        architecturePlan.setStatus(ArchitecturePlanStatus.REJECTED);

        ArchitecturePlan savedPlan =
                architecturePlanRepository.save(architecturePlan);

        log.info("Architecture plan rejected: {}", savedPlan.getId());

        return mapToResponse(savedPlan);
    }
}
