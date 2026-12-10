
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ModelProvider;

import java.time.Instant;
import java.util.UUID;

public record ChatResponse(

        String requestId,

        UUID conversationId,

        String response,

        String modelUsed,

        ModelProvider provider,

        Instant createdAt,

        TokenUsageResponse tokenUsage

) {}
