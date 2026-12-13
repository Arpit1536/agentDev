
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.DevelopmentTask;
import com.arpit.agentdev.model.enums.DevelopmentTaskStatus;
import com.arpit.agentdev.model.enums.TaskPriority;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DevelopmentTaskRepository
        extends JpaRepository<DevelopmentTask, UUID> {

    List<DevelopmentTask> findByPhaseIdOrderByTaskOrderAsc(UUID phaseId);

    List<DevelopmentTask> findByPhaseIdIn(List<UUID> phaseIds);

    List<DevelopmentTask> findByStatus(DevelopmentTaskStatus status);

    List<DevelopmentTask> findByPriority(TaskPriority priority);

    void deleteByPhaseId(UUID phaseId);
}
