
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.ProjectMemory;
import com.arpit.agentdev.model.enums.ProjectMemoryType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectMemoryRepository
        extends JpaRepository<ProjectMemory, UUID> {



    List<ProjectMemory> findByProjectId(UUID projectId);

    Optional<ProjectMemory> findByProjectIdAndMemoryType(
            UUID projectId,
            ProjectMemoryType memoryType
    );

    List<ProjectMemory> findByProjectIdOrderByUpdatedAtDesc(
            UUID projectId
    );

    boolean existsByProjectIdAndMemoryType(
            UUID projectId,
            ProjectMemoryType memoryType
    );
}
