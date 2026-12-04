package com.arpit.agentdev.mapper;

import com.arpit.agentdev.model.Conversation;
import com.arpit.agentdev.model.Message;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ConversationMapper {

    public record ConversationView(
            Long id,
            Long projectId,
            String title,
            String modelProvider,
            long messageCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
    }

    public record MessageView(
            Long id,
            String role,
            String content,
            Integer tokenCount,
            LocalDateTime createdAt) {
    }

    public ConversationView toView(Conversation conversation, long messageCount) {
        return new ConversationView(
                conversation.getId(),
                conversation.getProject() != null ? conversation.getProject().getId() : null,
                conversation.getTitle(),
                conversation.getModelProvider() != null ? conversation.getModelProvider().name() : null,
                messageCount,
                conversation.getCreatedAt(),
                conversation.getUpdatedAt());
    }

    public MessageView toMessageView(Message message) {
        return new MessageView(
                message.getId(),
                message.getRole(),
                message.getContent(),
                message.getTokenCount(),
                message.getCreatedAt());
    }
}
