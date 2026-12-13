
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ProjectMemoryType;

import java.time.Instant;
import java.util.UUID;

public record ProjectMemoryResponse(

        UUID id,

        UUID projectId,

        ProjectMemoryType memoryType,

        String content,

        Integer version,

        UUID sourceConversationId,

        Instant createdAt,

        Instant updatedAt

) {}
