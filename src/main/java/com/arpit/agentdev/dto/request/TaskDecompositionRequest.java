
package com.arpit.agentdev.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TaskDecompositionRequest(

        @NotNull(message = "Architecture plan ID is required")
        UUID architecturePlanId

) {}
