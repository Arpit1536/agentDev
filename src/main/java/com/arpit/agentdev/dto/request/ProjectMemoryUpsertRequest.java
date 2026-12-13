
package com.arpit.agentdev.dto.request;

import com.arpit.agentdev.model.enums.ProjectMemoryType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ProjectMemoryUpsertRequest(

        @NotNull(message = "Memory type is required")
        ProjectMemoryType memoryType,

        @NotBlank(message = "Memory content is required")
        String content,

        UUID sourceConversationId

) {}
