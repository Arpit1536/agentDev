
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ModelProvider;

import java.time.Instant;

public record ChatResponse(

        String requestId,

        String response,

        String modelUsed,

        ModelProvider provider,

        Instant createdAt,

        TokenUsageResponse tokenUsage

) {
}
