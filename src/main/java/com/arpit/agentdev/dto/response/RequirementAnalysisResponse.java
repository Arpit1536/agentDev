
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.RequirementStatus;

import java.util.List;
import java.util.UUID;

public record RequirementAnalysisResponse(

        UUID sessionId,

        UUID conversationId,

        String assistantMessage,

        List<String> clarificationQuestions,

        RequirementStatus status,

        String finalizedRequirements

) {}
