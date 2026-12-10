
package com.arpit.agentdev.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RequirementAnswerRequest(

        @NotBlank(message = "Answer cannot be empty")
        @Size(max = 10000, message = "Answer is too long")
        String answer,

        UUID conversationId

) {}
