
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.response.*;
import com.arpit.agentdev.model.entity.Conversation;
import com.arpit.agentdev.model.entity.Message;
import com.arpit.agentdev.model.enums.AiTaskType;
import com.arpit.agentdev.model.enums.MessageRole;
import com.arpit.agentdev.repository.ConversationRepository;
import com.arpit.agentdev.repository.MessageRepository;
import com.arpit.agentdev.repository.ProjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final ProjectRepository projectRepository;

    // Constructor injection
    public ConversationService(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            ProjectRepository projectRepository) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.projectRepository = projectRepository;
    }

    // Original method retained for backward compatibility
    @Transactional
    public Conversation getOrCreateConversation(
            UUID conversationId,
            String firstMessage) {

        return getOrCreateConversation(
                conversationId,
                firstMessage,
                null
        );
    }

    // Create a new conversation or retrieve an existing one
    @Transactional
    public Conversation getOrCreateConversation(
            UUID conversationId,
            String firstMessage,
            UUID projectId) {

        // Validate project if projectId is provided
        if (projectId != null &&
                !projectRepository.existsById(projectId)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Project not found"
            );
        }

        // Continue existing conversation
        if (conversationId != null) {

            Conversation conversation = conversationRepository
                    .findById(conversationId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Conversation not found"
                    ));

            // Associate project if conversation has no project yet
            if (projectId != null) {

                if (conversation.getProjectId() == null) {

                    conversation.setProjectId(projectId);
                    conversationRepository.save(conversation);

                } else if (!conversation.getProjectId().equals(projectId)) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Conversation is already associated with another project"
                    );
                }
            }

            return conversation;
        }

        // Create a new conversation
        String title = firstMessage.trim();

        if (title.length() > 80) {
            title = title.substring(0, 77) + "...";
        }

        Conversation conversation = new Conversation(
                UUID.randomUUID(),
                title
        );

        // Associate project with the new conversation
        conversation.setProjectId(projectId);

        return conversationRepository.save(conversation);
    }

    // Retrieve all messages belonging to a conversation
    @Transactional(readOnly = true)
    public List<Message> getMessages(UUID conversationId) {

        return messageRepository
                .findByConversation_IdOrderByCreatedAtAsc(conversationId);
    }

    // Save a user or assistant message
    @Transactional
    public void saveMessage(
            UUID conversationId,
            MessageRole role,
            String content,
            String modelName,
            AiTaskType taskType,
            TokenUsageResponse tokenUsage) {

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found"
                ));

        Long inputTokens = null;
        Long outputTokens = null;
        Long totalTokens = null;

        if (tokenUsage != null) {
            inputTokens = tokenUsage.inputTokens();
            outputTokens = tokenUsage.outputTokens();
            totalTokens = tokenUsage.totalTokens();
        }

        Message message = new Message(
                conversation,
                role,
                content,
                modelName,
                taskType,
                inputTokens,
                outputTokens,
                totalTokens
        );

        messageRepository.save(message);

        // Update conversation activity timestamp
        conversation.setUpdatedAt(Instant.now());

        conversationRepository.save(conversation);
    }

    // Retrieve all conversations
    @Transactional(readOnly = true)
    public List<ConversationSummaryResponse> getAllConversations() {

        return conversationRepository
                .findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(conversation -> new ConversationSummaryResponse(
                        conversation.getId(),
                        conversation.getTitle(),
                        conversation.getCreatedAt(),
                        conversation.getUpdatedAt()
                ))
                .toList();
    }

    // Retrieve one conversation with its message history
    @Transactional(readOnly = true)
    public ConversationDetailResponse getConversationDetails(
            UUID conversationId) {

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found"
                ));

        List<MessageResponse> messages = getMessages(conversationId)
                .stream()
                .map(message -> new MessageResponse(
                        message.getId(),
                        message.getRole(),
                        message.getContent(),
                        message.getModelName(),
                        message.getTaskType(),
                        message.getInputTokens(),
                        message.getOutputTokens(),
                        message.getTotalTokens(),
                        message.getCreatedAt()
                ))
                .toList();

        return new ConversationDetailResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt(),
                messages
        );
    }

    // Delete a conversation
    @Transactional
    public void deleteConversation(UUID conversationId) {

        Conversation conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found"
                ));

        conversationRepository.delete(conversation);
    }
}
