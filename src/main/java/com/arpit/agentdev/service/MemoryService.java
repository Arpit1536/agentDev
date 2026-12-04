package com.arpit.agentdev.service;

import com.arpit.agentdev.exception.ResourceNotFoundException;
import com.arpit.agentdev.model.Project;
import com.arpit.agentdev.model.ProjectMemory;
import com.arpit.agentdev.repository.MemoryRepository;
import com.arpit.agentdev.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final ProjectRepository projectRepository;

    public MemoryService(MemoryRepository memoryRepository, ProjectRepository projectRepository) {
        this.memoryRepository = memoryRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public ProjectMemory remember(Long projectId, String key, String content, String category) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("memory key must not be blank");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("memory content must not be blank");
        }
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        ProjectMemory memory = memoryRepository.findByProjectIdAndMemoryKey(projectId, key)
                .orElseGet(() -> ProjectMemory.builder()
                        .project(project)
                        .memoryKey(key)
                        .build());
        memory.setContent(content);
        memory.setCategory(category);
        return memoryRepository.save(memory);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemory> list(Long projectId) {
        return memoryRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemory> search(Long projectId, String query) {
        if (query == null || query.isBlank()) {
            return list(projectId);
        }
        return memoryRepository.findByProjectIdAndContentContainingIgnoreCase(projectId, query);
    }

    @Transactional
    public void delete(Long memoryId) {
        ProjectMemory memory = memoryRepository.findById(memoryId)
                .orElseThrow(() -> new ResourceNotFoundException("ProjectMemory", memoryId));
        memoryRepository.delete(memory);
    }
}
