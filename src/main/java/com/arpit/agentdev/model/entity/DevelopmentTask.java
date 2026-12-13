
package com.arpit.agentdev.model.entity;

import com.arpit.agentdev.model.enums.DevelopmentTaskStatus;
import com.arpit.agentdev.model.enums.TaskComplexity;
import com.arpit.agentdev.model.enums.TaskPriority;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "development_tasks")
public class DevelopmentTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "phase_id", nullable = false)
    private UUID phaseId;

    @Column(nullable = false, length = 250)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "task_order", nullable = false)
    private Integer taskOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskPriority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskComplexity complexity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DevelopmentTaskStatus status;

    @Column(name = "estimated_hours")
    private Double estimatedHours;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public DevelopmentTask() {
    }

    public DevelopmentTask(UUID phaseId, String title, Integer taskOrder) {
        this.phaseId = phaseId;
        this.title = title;
        this.taskOrder = taskOrder;
        this.priority = TaskPriority.MEDIUM;
        this.complexity = TaskComplexity.MEDIUM;
        this.status = DevelopmentTaskStatus.NOT_STARTED;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getPhaseId() {
        return phaseId;
    }

    public void setPhaseId(UUID phaseId) {
        this.phaseId = phaseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getTaskOrder() {
        return taskOrder;
    }

    public void setTaskOrder(Integer taskOrder) {
        this.taskOrder = taskOrder;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public TaskComplexity getComplexity() {
        return complexity;
    }

    public void setComplexity(TaskComplexity complexity) {
        this.complexity = complexity;
    }

    public DevelopmentTaskStatus getStatus() {
        return status;
    }

    public void setStatus(DevelopmentTaskStatus status) {
        this.status = status;
    }

    public Double getEstimatedHours() {
        return estimatedHours;
    }

    public void setEstimatedHours(Double estimatedHours) {
        this.estimatedHours = estimatedHours;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
