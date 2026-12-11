
package com.arpit.agentdev.model.entity;

import com.arpit.agentdev.model.enums.ArchitecturePlanStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "architecture_plans")
public class ArchitecturePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "requirement_session_id", nullable = false)
    private UUID requirementSessionId;

    @Column(name = "architecture_content", columnDefinition = "TEXT")
    private String architectureContent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ArchitecturePlanStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ArchitecturePlan() {
    }

    public ArchitecturePlan(UUID requirementSessionId) {
        this.requirementSessionId = requirementSessionId;
        this.status = ArchitecturePlanStatus.GENERATED;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getRequirementSessionId() {
        return requirementSessionId;
    }

    public void setRequirementSessionId(UUID requirementSessionId) {
        this.requirementSessionId = requirementSessionId;
    }

    public String getArchitectureContent() {
        return architectureContent;
    }

    public void setArchitectureContent(String architectureContent) {
        this.architectureContent = architectureContent;
    }

    public ArchitecturePlanStatus getStatus() {
        return status;
    }

    public void setStatus(ArchitecturePlanStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
