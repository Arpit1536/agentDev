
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
    private final WorkspacePathService workspacePathService;

    // Constructor injection
    public ProjectService(
            ProjectRepository projectRepository,
            WorkspacePathService workspacePathService
    ) {
        this.projectRepository = projectRepository;
        this.workspacePathService = workspacePathService;
    }

    // 1. Create a new project and its local workspace
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {

        // 1.1 Check whether a project with the same name exists
        if (projectRepository.existsByNameIgnoreCase(
                request.name().trim()
        )) {
            throw new IllegalArgumentException(
                    "A project with this name already exists"
            );
        }

        // 1.2 Create the project entity
        Project project = new Project(
                request.name().trim(),
                request.description()
        );

        project.setStatus(ProjectStatus.ACTIVE);

        // 1.3 Create a local workspace directory for the project
        String workspacePath =
                workspacePathService.createWorkspace(project.getName());

        // 1.4 Associate the workspace path with the project
        project.setWorkspacePath(workspacePath);

        // 1.5 Save the project in the database
        Project savedProject = projectRepository.save(project);

        return mapToResponse(savedProject);
    }

    // 2. Retrieve a project using its ID
    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID projectId) {

        Project project = getProjectEntity(projectId);

        return mapToResponse(project);
    }

    // 3. Retrieve all active projects
    @Transactional(readOnly = true)
    public List<ProjectResponse> getActiveProjects() {

        return projectRepository
                .findByStatusOrderByUpdatedAtDesc(ProjectStatus.ACTIVE)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // 4. Archive a project
    @Transactional
    public ProjectResponse archiveProject(UUID projectId) {

        Project project = getProjectEntity(projectId);

        project.setStatus(ProjectStatus.ARCHIVED);

        return mapToResponse(projectRepository.save(project));
    }

    // 5. Retrieve and validate a project entity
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

    // 6. Convert Project entity into ProjectResponse DTO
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
