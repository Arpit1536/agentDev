
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.AiTaskType;
import com.arpit.agentdev.model.enums.MessageRole;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        MessageRole role,
        String content,
        String modelName,
        AiTaskType taskType,
        Long inputTokens,
        Long outputTokens,
        Long totalTokens,
        Instant createdAt
) {}
