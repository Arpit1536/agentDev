package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.Requirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequirementRepository extends JpaRepository<Requirement, Long> {

    List<Requirement> findByProjectIdOrderByCreatedAtAsc(Long projectId);
}
