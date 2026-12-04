package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ProjectRequest;
import com.arpit.agentdev.dto.response.ProjectResponse;
import com.arpit.agentdev.enums.ProjectStatus;
import com.arpit.agentdev.exception.ResourceNotFoundException;
import com.arpit.agentdev.mapper.ProjectMapper;
import com.arpit.agentdev.model.Project;
import com.arpit.agentdev.model.User;
import com.arpit.agentdev.repository.ProjectRepository;
import com.arpit.agentdev.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMapper projectMapper;

    public ProjectService(ProjectRepository projectRepository,
            UserRepository userRepository,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.projectMapper = projectMapper;
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        Project project = projectMapper.toEntity(request);
        applyOwner(project, request.getOwnerId());
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(Long id) {
        return projectMapper.toResponse(getProject(id));
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request) {
        Project project = getProject(id);
        projectMapper.updateEntity(project, request);
        if (request.getOwnerId() != null) {
            applyOwner(project, request.getOwnerId());
        }
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateStatus(Long id, ProjectStatus status) {
        Project project = getProject(id);
        project.setStatus(status);
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional
    public void delete(Long id) {
        projectRepository.delete(getProject(id));
    }

    @Transactional(readOnly = true)
    public Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
    }

    private void applyOwner(Project project, Long ownerId) {
        if (ownerId == null) {
            return;
        }
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", ownerId));
        project.setOwner(owner);
    }
}
