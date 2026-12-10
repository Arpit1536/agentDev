
package com.arpit.agentdev.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RequirementStartRequest(

        @NotNull(message = "Conversation ID is required")
        UUID conversationId,

        @NotBlank(message = "Project description cannot be empty")
        @Size(max = 10000, message = "Project description is too long")
        String initialDescription

) {}
