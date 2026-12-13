package com.arpit.agentdev.dto.response;

import java.util.List;
import java.util.UUID;

public record SemanticSearchResponse(
        UUID projectId,
        String query,
        int resultsCount,
        List<RetrievedContextResponse> results
) {
}