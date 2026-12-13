
package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.model.enums.DevelopmentTaskStatus;
import com.arpit.agentdev.model.enums.TaskComplexity;
import com.arpit.agentdev.model.enums.TaskPriority;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DevelopmentTaskResponse(

        UUID id,

        UUID phaseId,

        String title,

        String description,

        Integer taskOrder,

        TaskPriority priority,

        TaskComplexity complexity,

        DevelopmentTaskStatus status,

        Double estimatedHours,

        List<TaskDependencyResponse> dependencies,

        Instant createdAt,

        Instant updatedAt

) {}
