
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.response.TokenUsageResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

@Service
public class TokenUsageService {

    private static final Logger log =
            LoggerFactory.getLogger(TokenUsageService.class);

    // Extract actual token usage from the AI response
    public TokenUsageResponse extractUsage(ChatResponse chatResponse) {

        // Check whether response metadata is available
        if (chatResponse == null ||
                chatResponse.getMetadata() == null) {

            log.warn("Chat response metadata is unavailable.");

            return new TokenUsageResponse(null, null, null);
        }

        // Get token usage metadata
        Usage usage = chatResponse.getMetadata().getUsage();

        if (usage == null) {

            log.warn("Token usage information is unavailable.");

            return new TokenUsageResponse(null, null, null);
        }

        // Extract actual token counts
        Integer inputTokens = usage.getPromptTokens();
        Integer outputTokens = usage.getCompletionTokens();
        Integer totalTokens = usage.getTotalTokens();

        log.info(
                "Token usage - Input: {}, Output: {}, Total: {}",
                inputTokens,
                outputTokens,
                totalTokens
        );

        // Convert Integer values to Long for our response DTO
        return new TokenUsageResponse(
                inputTokens == null ? null : inputTokens.longValue(),
                outputTokens == null ? null : outputTokens.longValue(),
                totalTokens == null ? null : totalTokens.longValue()
        );
    }
}
