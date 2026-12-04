package com.arpit.agentdev.repository;

import com.arpit.agentdev.enums.TaskStatus;
import com.arpit.agentdev.model.DevelopmentTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<DevelopmentTask, Long> {

    List<DevelopmentTask> findByProjectIdOrderByOrderIndexAsc(Long projectId);

    List<DevelopmentTask> findByProjectIdAndStatusOrderByOrderIndexAsc(Long projectId, TaskStatus status);

    long countByProjectId(Long projectId);

    long countByProjectIdAndStatus(Long projectId, TaskStatus status);

    void deleteByProjectIdAndStatus(Long projectId, TaskStatus status);
}
