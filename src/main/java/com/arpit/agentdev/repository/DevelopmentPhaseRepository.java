
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.DevelopmentPhase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DevelopmentPhaseRepository
        extends JpaRepository<DevelopmentPhase, UUID> {

    List<DevelopmentPhase> findByPlanIdOrderByPhaseOrderAsc(UUID planId);

    List<DevelopmentPhase> findByPlanId(UUID planId);

    void deleteByPlanId(UUID planId);
}
