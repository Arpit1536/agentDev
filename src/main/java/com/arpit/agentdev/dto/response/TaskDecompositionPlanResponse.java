
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.TaskDecompositionStatus;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TaskDecompositionPlanResponse(

        UUID id,

        UUID architecturePlanId,

        String planSummary,

        TaskDecompositionStatus status,

        List<DevelopmentPhaseResponse> phases,

        Instant createdAt,

        Instant updatedAt

) {}
