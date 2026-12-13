
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ProjectCreateRequest;
import com.arpit.agentdev.dto.response.ProjectResponse;
import com.arpit.agentdev.model.entity.Project;
import com.arpit.agentdev.model.enums.ProjectStatus;
import com.arpit.agentdev.repository.ProjectRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    // Create project
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {

        if (projectRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalArgumentException(
                    "A project with this name already exists"
            );
        }

        Project project = new Project(
                request.name().trim(),
                request.description()
        );

        project.setStatus(ProjectStatus.ACTIVE);

        return mapToResponse(projectRepository.save(project));
    }

    // Get project by ID
    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID projectId) {

        Project project = getProjectEntity(projectId);

        return mapToResponse(project);
    }

    // Get all active projects
    @Transactional(readOnly = true)
    public List<ProjectResponse> getActiveProjects() {

        return projectRepository
                .findByStatusOrderByUpdatedAtDesc(ProjectStatus.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Archive project
    @Transactional
    public ProjectResponse archiveProject(UUID projectId) {

        Project project = getProjectEntity(projectId);

        project.setStatus(ProjectStatus.ARCHIVED);

        return mapToResponse(projectRepository.save(project));
    }

    // Shared project validation
    public Project getProjectEntity(UUID projectId) {

        if (projectId == null) {
            throw new IllegalArgumentException(
                    "Project ID is required"
            );
        }

        return projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Project not found: " + projectId
                        )
                );
    }

    private ProjectResponse mapToResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }
}
