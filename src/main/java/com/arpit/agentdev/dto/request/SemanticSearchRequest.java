package com.arpit.agentdev.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SemanticSearchRequest(

        @NotBlank(message = "Search query cannot be empty")
        String query,

        @Min(1)
        @Max(20)
        Integer topK

) {
}