package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ModelProvider;
import java.util.List;

public record ModelInfoResponse(

        String modelName,

        ModelProvider provider,

        List<String> capabilities,

        boolean local,

        boolean installed,

        boolean loaded

) {
}