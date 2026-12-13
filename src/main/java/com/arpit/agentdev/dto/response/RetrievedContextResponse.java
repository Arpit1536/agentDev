package com.arpit.agentdev.dto.response;

import java.util.Map;

public record RetrievedContextResponse(
        String documentId,
        String content,
        Map<String, Object> metadata
) {
}