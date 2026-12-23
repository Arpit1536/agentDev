
package com.arpit.agentdev.dto.request;

import com.arpit.agentdev.model.enums.AiTaskType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ChatRequest(

        @NotBlank(message = "Message cannot be empty")
        @Size(max = 10000, message = "Message is too long")
        String message,

        AiTaskType taskType,

        UUID conversationId,

        UUID projectId

) {
}
