
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.ProjectStatus;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(

        UUID id,

        String name,

        String description,

        ProjectStatus status,

        Instant createdAt,

        Instant updatedAt

) {}
