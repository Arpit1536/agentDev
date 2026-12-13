
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.Conversation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationRepository
        extends JpaRepository<Conversation, UUID> {

    List<Conversation> findAllByOrderByUpdatedAtDesc();
    List<Conversation> findByProjectIdOrderByUpdatedAtDesc(UUID projectId);
}
