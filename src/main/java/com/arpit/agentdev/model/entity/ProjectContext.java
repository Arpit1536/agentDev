package com.arpit.agentdev.model.entity;

import com.arpit.agentdev.model.enums.ProjectContextType;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "project_contexts",
        indexes = {
                @Index(name = "idx_context_project", columnList = "project_id"),
                @Index(name = "idx_context_type", columnList = "context_type"),
                @Index(name = "idx_context_source", columnList = "source_type, source_id"),
                @Index(name = "idx_context_active", columnList = "is_active")
        }
)
public class ProjectContext {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "project_id", nullable = false)
    private UUID projectId;

    @Enumerated(EnumType.STRING)
    @Column(name = "context_type", nullable = false, length = 40)
    private ProjectContextType contextType;

    @Column(nullable = false, length = 250)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "source_type", length = 50)
    private String sourceType;

    @Column(name = "source_id")
    private UUID sourceId;

    @Column(nullable = false)
    private Integer importance = 3;

    @Column(name = "token_count", nullable = false)
    private Integer tokenCount = 0;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ProjectContext() {
    }

    public ProjectContext(
            UUID projectId,
            ProjectContextType contextType,
            String title,
            String content
    ) {
        this.projectId = projectId;
        this.contextType = contextType;
        this.title = title;
        this.content = content;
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

    public void setProjectId(UUID projectId) {
        this.projectId = projectId;
    }

    public void setContextType(ProjectContextType contextType) {
        this.contextType = contextType;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public void setSourceId(UUID sourceId) {
        this.sourceId = sourceId;
    }

    public void setImportance(Integer importance) {
        this.importance = importance;
    }

    public void setTokenCount(Integer tokenCount) {
        this.tokenCount = tokenCount;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

}