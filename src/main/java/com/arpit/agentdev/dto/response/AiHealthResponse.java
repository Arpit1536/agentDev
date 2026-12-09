package com.arpit.agentdev.dto.response;

import java.time.Instant;
import java.util.List;

public record AiHealthResponse(

        String overallStatus,

        Instant checkedAt,

        List<ProviderHealthResponse> providers

) {
}