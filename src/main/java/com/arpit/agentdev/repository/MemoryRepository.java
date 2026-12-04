package com.arpit.agentdev.repository;

import com.arpit.agentdev.model.ProjectMemory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemoryRepository extends JpaRepository<ProjectMemory, Long> {

    List<ProjectMemory> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    Optional<ProjectMemory> findByProjectIdAndMemoryKey(Long projectId, String memoryKey);

    List<ProjectMemory> findByProjectIdAndContentContainingIgnoreCase(Long projectId, String query);

    void deleteByProjectId(Long projectId);
}
