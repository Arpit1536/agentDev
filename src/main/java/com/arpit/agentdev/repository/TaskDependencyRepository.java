
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.TaskDependency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TaskDependencyRepository
        extends JpaRepository<TaskDependency, UUID> {

    List<TaskDependency> findByTaskId(UUID taskId);

    List<TaskDependency> findByDependsOnTaskId(UUID dependsOnTaskId);

    List<TaskDependency> findByTaskIdIn(List<UUID> taskIds);

    List<TaskDependency> findByDependsOnTaskIdIn(List<UUID> taskIds);

    boolean existsByTaskIdAndDependsOnTaskId(
            UUID taskId,
            UUID dependsOnTaskId
    );

    void deleteByTaskId(UUID taskId);

    void deleteByDependsOnTaskId(UUID dependsOnTaskId);
}
