
package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.entity.Project;
import com.arpit.agentdev.model.enums.ProjectStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    List<Project> findByStatusOrderByUpdatedAtDesc(ProjectStatus status);

    boolean existsByNameIgnoreCase(String name);
}
