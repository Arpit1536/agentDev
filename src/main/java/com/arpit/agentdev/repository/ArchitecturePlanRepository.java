
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.ArchitecturePlan;
import com.arpit.agentdev.model.enums.ArchitecturePlanStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ArchitecturePlanRepository
        extends JpaRepository<ArchitecturePlan, UUID> {

    List<ArchitecturePlan> findByRequirementSessionId(
            UUID requirementSessionId
    );

    Optional<ArchitecturePlan>
    findFirstByRequirementSessionIdOrderByCreatedAtDesc(
            UUID requirementSessionId
    );

    List<ArchitecturePlan> findByStatus(
            ArchitecturePlanStatus status
    );
}
