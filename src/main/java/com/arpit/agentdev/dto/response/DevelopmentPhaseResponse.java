
package com.arpit.agentdev.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DevelopmentPhaseResponse(

        UUID id,

        UUID planId,

        String name,

        String description,

        Integer phaseOrder,

        List<DevelopmentTaskResponse> tasks,

        Instant createdAt

) {}
