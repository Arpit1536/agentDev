
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.ProjectContext;
import com.arpit.agentdev.model.entity.ProjectMemory;
import com.arpit.agentdev.model.enums.ProjectContextType;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectContextRepository
        extends JpaRepository<ProjectContext, UUID> {
    List<ProjectContext> findByProjectIdAndActiveTrueOrderByImportanceDescUpdatedAtDesc(
            UUID projectId
    );

    List<ProjectContext> findByProjectIdAndContextTypeAndActiveTrue(
            UUID projectId,
            ProjectContextType contextType
    );

    List<ProjectContext> findByProjectIdAndActiveTrue(
            UUID projectId
    );

    Optional<ProjectContext> findByProjectIdAndId(
            UUID projectId,
            UUID id
    );

    List<ProjectContext> findByProjectIdAndSourceTypeAndSourceId(
            UUID projectId,
            String sourceType,
            UUID sourceId
    );

    boolean existsByProjectIdAndSourceTypeAndSourceIdAndContextType(
            UUID projectId,
            String sourceType,
            UUID sourceId,
            ProjectContextType contextType
    );
}
