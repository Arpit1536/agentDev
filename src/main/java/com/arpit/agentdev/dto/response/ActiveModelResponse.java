package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ModelProvider;

public record ActiveModelResponse(

        String routingMode,

        String defaultModel,

        ModelProvider defaultProvider,

        boolean cloudFallbackEnabled,

        String lastSelectedModel

) {
}