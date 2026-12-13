
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ProjectContextType;

import java.time.Instant;
import java.util.UUID;

public record ProjectContextResponse(

        UUID id,

        UUID projectId,

        ProjectContextType contextType,

        String title,

        String content,

        String sourceType,

        UUID sourceId,

        Integer importance,

        Integer tokenCount,

        boolean active,

        Instant createdAt,

        Instant updatedAt

) {}
