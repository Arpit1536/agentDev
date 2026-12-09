
package com.arpit.agentdev.dto.response;

public record TokenUsageResponse(

        Long inputTokens,

        Long outputTokens,

        Long totalTokens

) {
}
