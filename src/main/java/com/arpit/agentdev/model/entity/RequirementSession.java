
package com.arpit.agentdev.model.entity;

import com.arpit.agentdev.model.enums.RequirementStatus;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "requirement_sessions")
public class RequirementSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Conversation associated with this requirement session
    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    // Original description provided by the user
    @Column(name = "initial_description", nullable = false, columnDefinition = "TEXT")
    private String initialDescription;

    // Finalized requirements after AI analysis
    @Column(name = "finalized_requirements", columnDefinition = "TEXT")
    private String finalizedRequirements;

    // Current state of the requirement session
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private RequirementStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Required by JPA
    protected RequirementSession() {
    }

    // Constructor for creating a new session
    public RequirementSession(
            UUID conversationId,
            String initialDescription) {

        this.conversationId = conversationId;
        this.initialDescription = initialDescription;
        this.status = RequirementStatus.DRAFT;
    }

    // Automatically set timestamps before inserting
    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    // Automatically update timestamp before updating
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    // Getters and setters

    public UUID getId() {
        return id;
    }

    public UUID getConversationId() {
        return conversationId;
    }

    public void setConversationId(UUID conversationId) {
        this.conversationId = conversationId;
    }

    public String getInitialDescription() {
        return initialDescription;
    }

    public void setInitialDescription(String initialDescription) {
        this.initialDescription = initialDescription;
    }

    public String getFinalizedRequirements() {
        return finalizedRequirements;
    }

    public void setFinalizedRequirements(String finalizedRequirements) {
        this.finalizedRequirements = finalizedRequirements;
    }

    public RequirementStatus getStatus() {
        return status;
    }

    public void setStatus(RequirementStatus status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
