
package com.arpit.agentdev.controller;

import com.arpit.agentdev.dto.response.ConversationDetailResponse;
import com.arpit.agentdev.dto.response.ConversationSummaryResponse;
import com.arpit.agentdev.service.ConversationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    // Constructor injection
    public ConversationController(
            ConversationService conversationService) {

        this.conversationService = conversationService;
    }

    // Get all conversations
    @GetMapping
    public List<ConversationSummaryResponse> getAllConversations() {

        return conversationService.getAllConversations();
    }

    // Get one conversation with its messages
    @GetMapping("/{conversationId}")
    public ConversationDetailResponse getConversation(
            @PathVariable UUID conversationId) {

        return conversationService.getConversationDetails(
                conversationId
        );
    }

    // Delete a conversation
    @DeleteMapping("/{conversationId}")
    public ResponseEntity<Void> deleteConversation(
            @PathVariable UUID conversationId) {

        conversationService.deleteConversation(conversationId);

        return ResponseEntity.noContent().build();
    }
}
