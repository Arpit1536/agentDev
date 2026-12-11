
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ArchitecturePlanStatus;

import java.time.Instant;
import java.util.UUID;

public record ArchitecturePlanResponse(

        UUID id,

        UUID requirementSessionId,

        String architectureContent,

        ArchitecturePlanStatus status,

        Instant createdAt,

        Instant updatedAt

) {
}
