
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ChatRequest;
import com.arpit.agentdev.dto.request.RequirementAnswerRequest;
import com.arpit.agentdev.dto.request.RequirementStartRequest;
import com.arpit.agentdev.dto.response.ChatResponse;
import com.arpit.agentdev.dto.response.RequirementAnalysisResponse;
import com.arpit.agentdev.dto.response.RequirementSessionResponse;

import com.arpit.agentdev.model.entity.Conversation;
import com.arpit.agentdev.model.enums.AiTaskType;
import com.arpit.agentdev.model.enums.RequirementStatus;

import com.arpit.agentdev.repository.ConversationRepository;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RequirementAnalysisService {

    private static final Logger log =
            LoggerFactory.getLogger(RequirementAnalysisService.class);

    private final AiService aiService;
    private final RequirementService requirementService;
    private final ConversationRepository conversationRepository;
    private final ObjectMapper objectMapper;

    // Constructor injection
    public RequirementAnalysisService(
            AiService aiService,
            RequirementService requirementService,
            ConversationRepository conversationRepository,
            ObjectMapper objectMapper) {

        this.aiService = aiService;
        this.requirementService = requirementService;
        this.conversationRepository = conversationRepository;
        this.objectMapper = objectMapper;
    }

    // Step 1: Start requirement analysis
    public RequirementAnalysisResponse startAnalysis(
            RequirementStartRequest request) {

        log.info("Starting requirement analysis for conversation: {}",
                request.conversationId());

        // Retrieve the project associated with this conversation
        UUID projectId = getProjectId(request.conversationId());

        log.info("Associated project ID for requirement analysis: {}",
                projectId);

        // Create a new requirement session
        RequirementSessionResponse session =
                requirementService.createSession(
                        request.conversationId(),
                        request.initialDescription()
                );

        // Send the initial idea to the AI
        return analyze(
                session.id(),
                request.conversationId(),
                request.initialDescription(),
                projectId
        );
    }

    // Step 2: Process user's clarification answer
    public RequirementAnalysisResponse processAnswer(
            UUID sessionId,
            RequirementAnswerRequest request) {

        log.info("Processing requirement answer for session: {}",
                sessionId);

        // Retrieve the existing requirement session
        RequirementSessionResponse session =
                requirementService.getSession(sessionId);

        // Ensure the answer belongs to the correct conversation
        if (!session.conversationId().equals(request.conversationId())) {
            throw new IllegalArgumentException(
                    "Conversation ID does not match the requirement session."
            );
        }

        // Retrieve the project associated with this conversation
        UUID projectId = getProjectId(request.conversationId());

        log.info("Associated project ID for requirement analysis: {}",
                projectId);

        // Send the user's answer to the AI
        return analyze(
                sessionId,
                request.conversationId(),
                request.answer(),
                projectId
        );
    }

    // Retrieve project ID from the conversation
    private UUID getProjectId(UUID conversationId) {

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Conversation not found: " + conversationId
                ));

        return conversation.getProjectId();
    }

    // Step 3: Perform AI-based requirement analysis
    private RequirementAnalysisResponse analyze(
            UUID sessionId,
            UUID conversationId,
            String userMessage,
            UUID projectId) {

        // Prepare instructions for structured AI output
        String analysisPrompt = userMessage + """

                IMPORTANT OUTPUT INSTRUCTIONS:

                Analyze the software requirements using the conversation history.

                Return ONLY valid JSON.
                Do not use Markdown code blocks.
                Do not include explanations outside the JSON.

                Use exactly this JSON structure:

                {
                    "assistantMessage": "Your response to the user",
                    "clarificationQuestions": [
                        "Question 1",
                        "Question 2"
                    ],
                    "needsClarification": true,
                    "finalizedRequirements": null
                }

                When requirements are finalized, finalizedRequirements
                must be a JSON OBJECT, not a string.

                Example finalizedRequirements structure:

                {
                    "projectOverview": "...",
                    "objectives": [],
                    "userRoles": [],
                    "functionalRequirements": [],
                    "nonFunctionalRequirements": [],
                    "coreFeatures": [],
                    "businessRules": [],
                    "technicalConstraints": []
                }

                RULES:

                1. Ask relevant questions when important requirements
                   are missing or unclear.

                2. Do not ask questions that the user has already answered.

                3. Ask a maximum of 3 clarification questions per response.

                4. When sufficient information is available, set
                   needsClarification to false.

                5. When needsClarification is false, provide a complete
                   structured requirements document in finalizedRequirements.

                6. The finalized requirements should include:
                   - Project overview
                   - Project objectives
                   - User roles
                   - Functional requirements
                   - Non-functional requirements
                   - Core features
                   - Business rules
                   - Technical constraints

                7. Keep requirements concise, specific and well-organized.

                8. Never mark requirements as approved.
                   The user must approve them separately.

                9. If clarification is needed, finalizedRequirements
                   must be null.

                10. Always return valid JSON with all four fields.

                11. Close every JSON array and object correctly.

                12. Do not repeat information already present in
                    the conversation history.
                """;

        // Create AI request with project-aware context retrieval
        ChatRequest chatRequest = new ChatRequest(
                analysisPrompt,
                AiTaskType.REQUIREMENT_ANALYSIS,
                conversationId,
                projectId
        );

        log.info(
                "Starting AI requirement analysis. Session: {}, Project: {}",
                sessionId,
                projectId
        );

        // Call existing AI service
        ChatResponse chatResponse =
                aiService.generateResponse(chatRequest);

        // Validate AI response
        if (chatResponse.response() == null
                || chatResponse.response().isBlank()) {

            throw new IllegalStateException(
                    "AI returned an empty requirement analysis response."
            );
        }

        // Parse AI-generated JSON
        AiAnalysisResult result;

        String jsonResponse = cleanJson(chatResponse.response());

        // Log response details for debugging
        log.info("AI requirement response length: {} characters",
                jsonResponse.length());

        log.info("AI response ending: {}",
                jsonResponse.substring(
                        Math.max(0, jsonResponse.length() - 500)
                ));

        try {

            result = objectMapper.readValue(
                    jsonResponse,
                    AiAnalysisResult.class
            );

        } catch (Exception exception) {

            log.error("Failed to parse AI requirement analysis response",
                    exception);

            throw new IllegalStateException(
                    "AI returned an invalid requirement analysis response.",
                    exception
            );
        }

        // Validate essential response fields
        if (result.assistantMessage() == null
                || result.assistantMessage().isBlank()) {

            throw new IllegalStateException(
                    "AI did not provide an assistant message."
            );
        }

        // Determine session status using backend logic
        RequirementStatus status;

        String finalizedRequirements = null;

        if (result.needsClarification()) {

            // More information is required
            status = RequirementStatus.AWAITING_CLARIFICATION;

            requirementService.updateStatus(
                    sessionId,
                    status
            );

        } else {

            // Validate finalized requirements
            JsonNode requirementsNode = result.finalizedRequirements();

            if (requirementsNode == null
                    || !requirementsNode.isObject()
                    || requirementsNode.isEmpty()) {

                throw new IllegalStateException(
                        "AI did not provide valid finalized requirements."
                );
            }

            // Convert JSON object into a JSON string
            finalizedRequirements = requirementsNode.toString();

            // Save finalized requirements
            requirementService.saveFinalizedRequirements(
                    sessionId,
                    finalizedRequirements
            );

            status = RequirementStatus.AWAITING_APPROVAL;
        }

        log.info("Requirement analysis completed. Session: {}, Status: {}",
                sessionId, status);

        // Return analysis response
        return new RequirementAnalysisResponse(
                sessionId,
                conversationId,
                result.assistantMessage(),
                result.clarificationQuestions() == null
                        ? List.of()
                        : result.clarificationQuestions(),
                status,
                finalizedRequirements
        );
    }

    // Remove Markdown code fences if the model includes them
    private String cleanJson(String response) {

        String cleaned = response.trim();

        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }

        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }

        return cleaned.trim();
    }

    // Internal structure used to parse AI-generated JSON
    private record AiAnalysisResult(
            String assistantMessage,
            List<String> clarificationQuestions,
            boolean needsClarification,
            JsonNode finalizedRequirements
    ) {}
}
