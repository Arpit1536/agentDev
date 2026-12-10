package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ModelProvider;
import com.arpit.agentdev.model.enums.ProviderStatus;

public record ProviderHealthResponse(

        ModelProvider provider,

        ProviderStatus status,

        boolean reachable,

        Long latencyMs,

        String message

) {
}