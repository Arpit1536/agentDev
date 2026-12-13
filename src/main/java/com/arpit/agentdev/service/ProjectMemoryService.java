
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ProjectMemoryUpsertRequest;
import com.arpit.agentdev.dto.response.ProjectMemoryResponse;
import com.arpit.agentdev.model.entity.Conversation;
import com.arpit.agentdev.model.entity.ProjectMemory;
import com.arpit.agentdev.repository.ConversationRepository;
import com.arpit.agentdev.repository.ProjectMemoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectMemoryService {

    private final ProjectService projectService;
    private final ProjectMemoryRepository memoryRepository;
    private final ConversationRepository conversationRepository;

    public ProjectMemoryService(
            ProjectService projectService,
            ProjectMemoryRepository memoryRepository,
            ConversationRepository conversationRepository
    ) {
        this.projectService = projectService;
        this.memoryRepository = memoryRepository;
        this.conversationRepository = conversationRepository;
    }

    // ---------------------------------------------------------
    // 1. CREATE OR UPDATE PROJECT MEMORY
    // ---------------------------------------------------------

    @Transactional
    public ProjectMemoryResponse upsertMemory(
            UUID projectId,
            ProjectMemoryUpsertRequest request
    ) {

        // Verify that the project exists.
        projectService.getProjectEntity(projectId);

        // Validate conversation ownership, if supplied.
        validateSourceConversation(
                projectId,
                request.sourceConversationId()
        );

        String content = request.content().trim();

        ProjectMemory memory =
                memoryRepository
                        .findByProjectIdAndMemoryType(
                                projectId,
                                request.memoryType()
                        )
                        .orElse(null);

        // Create a new memory if one does not exist.
        if (memory == null) {

            memory = new ProjectMemory(
                    projectId,
                    request.memoryType(),
                    content
            );

        } else {

            // Only update and increment version when content changes.
            if (!memory.getContent().equals(content)) {

                memory.setContent(content);

                memory.setVersion(memory.getVersion() + 1);
            }
        }

        memory.setSourceConversationId(
                request.sourceConversationId()
        );

        ProjectMemory savedMemory =
                memoryRepository.save(memory);

        return mapToResponse(savedMemory);
    }

    // ---------------------------------------------------------
    // 2. GET ALL PROJECT MEMORIES
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ProjectMemoryResponse> getProjectMemories(
            UUID projectId
    ) {

        projectService.getProjectEntity(projectId);

        return memoryRepository
                .findByProjectIdOrderByUpdatedAtDesc(projectId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ---------------------------------------------------------
    // 3. GET MEMORY BY TYPE
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public ProjectMemoryResponse getMemoryByType(
            UUID projectId,
            com.arpit.agentdev.model.enums.ProjectMemoryType memoryType
    ) {

        projectService.getProjectEntity(projectId);

        ProjectMemory memory =
                memoryRepository
                        .findByProjectIdAndMemoryType(
                                projectId,
                                memoryType
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Project memory not found"
                                )
                        );

        return mapToResponse(memory);
    }

    // ---------------------------------------------------------
    // 4. VALIDATE SOURCE CONVERSATION
    // ---------------------------------------------------------

    private void validateSourceConversation(
            UUID projectId,
            UUID conversationId
    ) {

        if (conversationId == null) {
            return;
        }

        Conversation conversation =
                conversationRepository.findById(conversationId)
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
    // 5. ENTITY TO DTO MAPPING
    // ---------------------------------------------------------

    private ProjectMemoryResponse mapToResponse(
            ProjectMemory memory
    ) {

        return new ProjectMemoryResponse(
                memory.getId(),
                memory.getProjectId(),
                memory.getMemoryType(),
                memory.getContent(),
                memory.getVersion(),
                memory.getSourceConversationId(),
                memory.getCreatedAt(),
                memory.getUpdatedAt()
        );
    }
}
