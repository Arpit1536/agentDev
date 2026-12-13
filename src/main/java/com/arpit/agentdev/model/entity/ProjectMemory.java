package com.arpit.agentdev.model.entity;

import com.arpit.agentdev.model.enums.ProjectMemoryType;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "project_memories",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_memory_type",
                        columnNames = {"project_id", "memory_type"}
                )
        },
        indexes = {
                @Index(name = "idx_memory_project", columnList = "project_id"),
                @Index(name = "idx_memory_type", columnList = "memory_type")
        }
)
public class ProjectMemory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "memory_type", nullable = false, length = 40)
    private ProjectMemoryType memoryType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(name = "source_conversation_id")
    private UUID sourceConversationId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ProjectMemory() {
    }

    public ProjectMemory(
            UUID projectId,
            ProjectMemoryType memoryType,
            String content
    ) {
        this.projectId = projectId;
        this.memoryType = memoryType;
        this.content = content;
        this.version = 1;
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

    public UUID getProjectId() {
        return projectId;
    }

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public ProjectMemoryType getMemoryType() {
        return memoryType;
    }

    public void setMemoryType(ProjectMemoryType memoryType) {
        this.memoryType = memoryType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public UUID getSourceConversationId() {
        return sourceConversationId;
    }

    public void setSourceConversationId(UUID sourceConversationId) {
        this.sourceConversationId = sourceConversationId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}