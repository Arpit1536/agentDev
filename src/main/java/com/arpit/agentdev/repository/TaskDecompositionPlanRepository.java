
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.TaskDecompositionPlan;
import com.arpit.agentdev.model.enums.TaskDecompositionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskDecompositionPlanRepository
        extends JpaRepository<TaskDecompositionPlan, UUID> {

    Optional<TaskDecompositionPlan> findByArchitecturePlanId(UUID architecturePlanId);

    Optional<TaskDecompositionPlan> findFirstByArchitecturePlanIdOrderByCreatedAtDesc(
            UUID architecturePlanId
    );

    List<TaskDecompositionPlan> findByStatus(TaskDecompositionStatus status);
}
