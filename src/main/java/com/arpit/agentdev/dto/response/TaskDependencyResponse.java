
package com.arpit.agentdev.dto.response;

import java.time.Instant;
import java.util.UUID;

public record TaskDependencyResponse(

        UUID id,

        UUID taskId,

        UUID dependsOnTaskId,

        Instant createdAt

) {}
