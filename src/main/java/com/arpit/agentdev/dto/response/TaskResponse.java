package com.arpit.agentdev.dto.response;

import com.arpit.agentdev.enums.TaskPriority;
import com.arpit.agentdev.enums.TaskStatus;
import com.arpit.agentdev.model.DevelopmentTask;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;

    private Long projectId;

    private Long requirementId;

    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

    private Integer orderIndex;

    private String result;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static TaskResponse from(DevelopmentTask task) {
        return TaskResponse.builder()
                .id(task.getId())
                .projectId(task.getProject() != null ? task.getProject().getId() : null)
                .requirementId(task.getRequirement() != null ? task.getRequirement().getId() : null)
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .orderIndex(task.getOrderIndex())
                .result(task.getResult())
                .createdAt(task.getCreatedAt())
                .updatedAt(task.getUpdatedAt())
                .build();
    }
}
