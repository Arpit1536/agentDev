package com.arpit.agentdev.mapper;

import com.arpit.agentdev.dto.request.ProjectRequest;
import com.arpit.agentdev.dto.response.ProjectResponse;
import com.arpit.agentdev.enums.ProjectStatus;
import com.arpit.agentdev.model.Project;
import com.arpit.agentdev.model.User;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapper {

    public ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }
        User owner = project.getOwner();
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .ownerId(owner != null ? owner.getId() : null)
                .ownerName(owner != null ? displayName(owner) : null)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    public Project toEntity(ProjectRequest request) {
        return Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : ProjectStatus.DRAFT)
                .build();
    }

    public void updateEntity(Project project, ProjectRequest request) {
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }
    }

    private String displayName(User user) {
        return user.getDisplayName() != null && !user.getDisplayName().isBlank()
                ? user.getDisplayName()
                : user.getUsername();
    }
}
