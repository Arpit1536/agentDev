
package com.arpit.agentdev.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ArchitecturePlanRequest(

        @NotNull(message = "Requirement session ID is required")
        UUID requirementSessionId

) {
}
