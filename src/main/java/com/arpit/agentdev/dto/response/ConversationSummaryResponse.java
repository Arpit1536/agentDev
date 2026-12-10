
package com.arpit.agentdev.dto.response;

import java.time.Instant;
import java.util.UUID;

public record ConversationSummaryResponse(
        UUID id,
        String title,
        Instant createdAt,
        Instant updatedAt
) {}
