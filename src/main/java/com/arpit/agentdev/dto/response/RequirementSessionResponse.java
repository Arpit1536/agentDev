
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.RequirementStatus;

import java.time.Instant;
import java.util.UUID;

public record RequirementSessionResponse(

        UUID id,

        UUID conversationId,

        String initialDescription,

        String finalizedRequirements,

        RequirementStatus status,

        Instant createdAt,

        Instant updatedAt

) {}
