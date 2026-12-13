
package com.arpit.agentdev.dto.request;

import com.arpit.agentdev.model.enums.ProjectContextType;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ProjectContextCreateRequest(

        @NotNull(message = "Context type is required")
        ProjectContextType contextType,

        @NotBlank(message = "Context title is required")
        @Size(max = 250)
        String title,

        @NotBlank(message = "Context content is required")
        String content,

        @Size(max = 50)
        String sourceType,

        UUID sourceId,

        @NotNull(message = "Importance is required")
        @Min(1)
        @Max(5)
        Integer importance

) {}
