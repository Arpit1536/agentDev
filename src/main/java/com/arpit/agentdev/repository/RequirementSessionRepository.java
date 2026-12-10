
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.RequirementSession;
import com.arpit.agentdev.model.enums.RequirementStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RequirementSessionRepository
        extends JpaRepository<RequirementSession, UUID> {

    // Find all requirement sessions belonging to a conversation
    List<RequirementSession> findByConversationId(UUID conversationId);

    // Find a requirement session by its conversation ID
    Optional<RequirementSession> findFirstByConversationIdOrderByCreatedAtDesc(
            UUID conversationId
    );

    // Find sessions by their current status
    List<RequirementSession> findByStatus(RequirementStatus status);
}
