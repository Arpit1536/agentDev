
package com.arpit.agentdev.model.entity;

import com.arpit.agentdev.model.enums.TaskDecompositionStatus;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(name = "task_decomposition_plans")
public class TaskDecompositionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "architecture_plan_id", nullable = false)
    private UUID architecturePlanId;

    @Column(name = "plan_summary", columnDefinition = "TEXT")
    private String planSummary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TaskDecompositionStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public TaskDecompositionPlan() {
    }

    public TaskDecompositionPlan(UUID architecturePlanId) {
        this.architecturePlanId = architecturePlanId;
        this.status = TaskDecompositionStatus.GENERATED;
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

    public void setArchitecturePlanId(UUID architecturePlanId) {
        this.architecturePlanId = architecturePlanId;
    }

    public void setPlanSummary(String planSummary) {
        this.planSummary = planSummary;
    }

    public void setStatus(TaskDecompositionStatus status) {
        this.status = status;
    }

}
