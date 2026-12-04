package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    List<Conversation> findByProjectIdOrderByUpdatedAtDesc(Long projectId);
}
