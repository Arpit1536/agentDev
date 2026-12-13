
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ProjectContextCreateRequest;
import com.arpit.agentdev.dto.response.ProjectContextResponse;
import com.arpit.agentdev.model.entity.Conversation;
import com.arpit.agentdev.model.entity.ProjectContext;
import com.arpit.agentdev.model.enums.ProjectContextType;
import com.arpit.agentdev.repository.ConversationRepository;
import com.arpit.agentdev.repository.ProjectContextRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectContextService {

    private final ProjectService projectService;
    private final ProjectContextRepository contextRepository;
    private final ConversationRepository conversationRepository;

    public ProjectContextService(
            ProjectService projectService,
            ProjectContextRepository contextRepository,
            ConversationRepository conversationRepository
    ) {
        this.projectService = projectService;
        this.contextRepository = contextRepository;
        this.conversationRepository = conversationRepository;
    }

    // ---------------------------------------------------------
    // 1. CREATE PROJECT CONTEXT
    // ---------------------------------------------------------

    @Transactional
    public ProjectContextResponse createContext(
            UUID projectId,
            ProjectContextCreateRequest request
    ) {

        // Verify that the project exists.
        projectService.getProjectEntity(projectId);

        // Validate the source, if provided.
        validateContextSource(
                projectId,
                request.sourceType(),
                request.sourceId()
        );

        ProjectContext context = new ProjectContext(
                projectId,
                request.contextType(),
                request.title().trim(),
                request.content().trim()
        );

        context.setSourceType(normalizeSourceType(request.sourceType()));
        context.setSourceId(request.sourceId());

        context.setImportance(
                request.importance() != null
                        ? request.importance()
                        : 3
        );

        context.setTokenCount(estimateTokens(request.content()));

        context.setActive(true);

        ProjectContext savedContext =
                contextRepository.save(context);

        return mapToResponse(savedContext);
    }

    // ---------------------------------------------------------
    // 2. GET ALL ACTIVE CONTEXT
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ProjectContextResponse> getProjectContexts(
            UUID projectId
    ) {

        projectService.getProjectEntity(projectId);

        return contextRepository
                .findByProjectIdAndActiveTrueOrderByImportanceDescUpdatedAtDesc(
                        projectId
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ---------------------------------------------------------
    // 3. GET CONTEXT BY TYPE
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ProjectContextResponse> getContextByType(
            UUID projectId,
            ProjectContextType contextType
    ) {

        projectService.getProjectEntity(projectId);

        return contextRepository
                .findByProjectIdAndContextTypeAndActiveTrue(
                        projectId,
                        contextType
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ---------------------------------------------------------
    // 4. GET CONTEXT BY ID
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public ProjectContextResponse getContext(
            UUID projectId,
            UUID contextId
    ) {

        projectService.getProjectEntity(projectId);

        ProjectContext context =
                contextRepository.findByProjectIdAndId(
                        projectId,
                        contextId
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Context not found in this project"
                        )
                );

        return mapToResponse(context);
    }

    // ---------------------------------------------------------
    // 5. DEACTIVATE CONTEXT
    // ---------------------------------------------------------

    @Transactional
    public ProjectContextResponse deactivateContext(
            UUID projectId,
            UUID contextId
    ) {

        projectService.getProjectEntity(projectId);

        ProjectContext context =
                contextRepository.findByProjectIdAndId(
                        projectId,
                        contextId
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Context not found in this project"
                        )
                );

        context.setActive(false);

        return mapToResponse(
                contextRepository.save(context)
        );
    }

    // ---------------------------------------------------------
    // 6. VALIDATE CONTEXT SOURCE
    // ---------------------------------------------------------

    private void validateContextSource(
            UUID projectId,
            String sourceType,
            UUID sourceId
    ) {

        if (sourceType == null && sourceId == null) {
            return;
        }

        if (sourceType == null || sourceId == null) {
            throw new IllegalArgumentException(
                    "Both sourceType and sourceId must be provided together"
            );
        }

        String normalizedType = sourceType.trim()
                .toUpperCase();

        /*
         * Conversation is the first supported source type.
         * Other source types will be added when their project
         * ownership relationships are implemented.
         */
        if (!normalizedType.equals("CONVERSATION")) {
            throw new IllegalArgumentException(
                    "Unsupported context source type: " + sourceType
            );
        }

        Conversation conversation =
                conversationRepository.findById(sourceId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Source conversation not found"
                                )
                        );

        if (!projectId.equals(conversation.getProjectId())) {
            throw new IllegalArgumentException(
                    "Source conversation does not belong to this project"
            );
        }
    }

    // ---------------------------------------------------------
    // 7. TOKEN COUNT ESTIMATION
    // ---------------------------------------------------------

    private int estimateTokens(String content) {

        if (content == null || content.isBlank()) {
            return 0;
        }

        // Approximation: 1 token per 4 characters.
        return (content.length() + 3) / 4;
    }

    private String normalizeSourceType(String sourceType) {

        return sourceType == null
                ? null
                : sourceType.trim().toUpperCase();
    }

    // ---------------------------------------------------------
    // 8. ENTITY TO DTO MAPPING
    // ---------------------------------------------------------

    private ProjectContextResponse mapToResponse(
            ProjectContext context
    ) {

        return new ProjectContextResponse(
                context.getId(),
                context.getProjectId(),
                context.getContextType(),
                context.getTitle(),
                context.getContent(),
                context.getSourceType(),
                context.getSourceId(),
                context.getImportance(),
                context.getTokenCount(),
                context.isActive(),
                context.getCreatedAt(),
                context.getUpdatedAt()
        );
    }
}
