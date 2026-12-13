
package com.arpit.agentdev.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectCreateRequest(

        @NotBlank(message = "Project name is required")
        @Size(max = 200, message = "Project name cannot exceed 200 characters")
        String name,

        String description

) {}
