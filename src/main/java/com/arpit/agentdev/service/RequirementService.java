
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.response.RequirementSessionResponse;
import com.arpit.agentdev.model.entity.RequirementSession;
import com.arpit.agentdev.model.enums.RequirementStatus;
import com.arpit.agentdev.repository.RequirementSessionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RequirementService {

    private final RequirementSessionRepository requirementSessionRepository;

    // Constructor injection
    public RequirementService(
            RequirementSessionRepository requirementSessionRepository) {

        this.requirementSessionRepository = requirementSessionRepository;
    }

    // Step 1: Create a new requirement session
    @Transactional
    public RequirementSessionResponse createSession(
            UUID conversationId,
            String initialDescription) {

        RequirementSession session = new RequirementSession(
                conversationId,
                initialDescription
        );

        RequirementSession savedSession =
                requirementSessionRepository.save(session);

        return mapToResponse(savedSession);
    }

    // Step 2: Retrieve a requirement session using its ID
    @Transactional(readOnly = true)
    public RequirementSessionResponse getSession(UUID sessionId) {

        RequirementSession session = requirementSessionRepository
                .findById(sessionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Requirement session not found: " + sessionId
                        )
                );

        return mapToResponse(session);
    }

    // Step 3: Retrieve the latest session for a conversation
    @Transactional(readOnly = true)
    public RequirementSessionResponse getLatestSession(
            UUID conversationId) {

        RequirementSession session = requirementSessionRepository
                .findFirstByConversationIdOrderByCreatedAtDesc(conversationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No requirement session found for conversation: "
                                        + conversationId
                        )
                );

        return mapToResponse(session);
    }

    // Step 4: Update the status of a requirement session
    @Transactional
    public RequirementSessionResponse updateStatus(
            UUID sessionId,
            RequirementStatus newStatus) {

        RequirementSession session = findSessionOrThrow(sessionId);

        session.setStatus(newStatus);

        RequirementSession updatedSession =
                requirementSessionRepository.save(session);

        return mapToResponse(updatedSession);
    }

    // Step 5: Save finalized requirements
    @Transactional
    public RequirementSessionResponse saveFinalizedRequirements(
            UUID sessionId,
            String finalizedRequirements) {

        RequirementSession session = findSessionOrThrow(sessionId);

        session.setFinalizedRequirements(finalizedRequirements);

        // Requirements are prepared and waiting for user approval
        session.setStatus(RequirementStatus.AWAITING_APPROVAL);

        RequirementSession updatedSession =
                requirementSessionRepository.save(session);

        return mapToResponse(updatedSession);
    }

    // Helper method: Find session or throw an exception
    private RequirementSession findSessionOrThrow(UUID sessionId) {

        return requirementSessionRepository
                .findById(sessionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Requirement session not found: " + sessionId
                        )
                );
    }

    // Helper method: Convert entity into response DTO
    private RequirementSessionResponse mapToResponse(
            RequirementSession session) {

        return new RequirementSessionResponse(
                session.getId(),
                session.getConversationId(),
                session.getInitialDescription(),
                session.getFinalizedRequirements(),
                session.getStatus(),
                session.getCreatedAt(),
                session.getUpdatedAt()
        );
    }
}
