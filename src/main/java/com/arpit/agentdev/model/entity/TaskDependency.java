
package com.arpit.agentdev.model.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "task_dependencies",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_task_dependency",
                        columnNames = {"task_id", "depends_on_task_id"}
                )
        },
        indexes = {
                @Index(name = "idx_dependency_task", columnList = "task_id"),
                @Index(name = "idx_dependency_prerequisite", columnList = "depends_on_task_id")
        }
)
public class TaskDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // The task that has a dependency
    @Column(name = "task_id", nullable = false)
    private UUID taskId;

    // The task that must be completed first
    @Column(name = "depends_on_task_id", nullable = false)
    private UUID dependsOnTaskId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public TaskDependency() {
    }

    public TaskDependency(UUID taskId, UUID dependsOnTaskId) {
        this.taskId = taskId;
        this.dependsOnTaskId = dependsOnTaskId;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public UUID getDependsOnTaskId() {
        return dependsOnTaskId;
    }

    public void setDependsOnTaskId(UUID dependsOnTaskId) {
        this.dependsOnTaskId = dependsOnTaskId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
