package com.arpit.agentdev.service;

import com.arpit.agentdev.exception.ResourceNotFoundException;
import com.arpit.agentdev.model.DevelopmentTask;
import com.arpit.agentdev.model.Project;
import com.arpit.agentdev.model.ProjectMemory;
import com.arpit.agentdev.model.Requirement;
import com.arpit.agentdev.repository.MemoryRepository;
import com.arpit.agentdev.repository.ProjectRepository;
import com.arpit.agentdev.repository.RequirementRepository;
import com.arpit.agentdev.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContextService {

    private static final int MAX_TASKS_IN_CONTEXT = 25;

    private final ProjectRepository projectRepository;
    private final RequirementRepository requirementRepository;
    private final TaskRepository taskRepository;
    private final MemoryRepository memoryRepository;

    public ContextService(ProjectRepository projectRepository,
            RequirementRepository requirementRepository,
            TaskRepository taskRepository,
            MemoryRepository memoryRepository) {
        this.projectRepository = projectRepository;
        this.requirementRepository = requirementRepository;
        this.taskRepository = taskRepository;
        this.memoryRepository = memoryRepository;
    }

    @Transactional(readOnly = true)
    public String buildProjectContext(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new com.arpit.agentdev.exception.ResourceNotFoundException("Project", projectId));

        List<Requirement> requirements = requirementRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
        List<DevelopmentTask> tasks = taskRepository.findByProjectIdOrderByOrderIndexAsc(projectId);
        List<ProjectMemory> memories = memoryRepository.findByProjectIdOrderByCreatedAtDesc(projectId);

        StringBuilder context = new StringBuilder();
        context.append("Project: ").append(project.getName()).append('\n');
        context.append("Status: ").append(project.getStatus()).append('\n');
        context.append("Description: ").append(orNone(project.getDescription())).append("\n\n");

        context.append("Requirements:\n");
        if (requirements.isEmpty()) {
            context.append("- none\n");
        } else {
            for (Requirement requirement : requirements) {
                context.append("- [").append(requirement.getPriority()).append("] ")
                        .append(requirement.getTitle());
                if (requirement.getDescription() != null && !requirement.getDescription().isBlank()) {
                    context.append(": ").append(requirement.getDescription());
                }
                context.append('\n');
            }
        }

        context.append("\nTasks:\n");
        if (tasks.isEmpty()) {
            context.append("- none\n");
        } else {
            tasks.stream().limit(MAX_TASKS_IN_CONTEXT).forEach(task -> context
                    .append("- [").append(task.getStatus()).append("] ")
                    .append(task.getTitle()).append('\n'));
        }

        context.append("\nProject memory:\n");
        if (memories.isEmpty()) {
            context.append("- none\n");
        } else {
            for (ProjectMemory memory : memories) {
                context.append("- ").append(memory.getMemoryKey()).append(": ")
                        .append(memory.getContent()).append('\n');
            }
        }

        return context.toString();
    }

    @Transactional(readOnly = true)
    public String buildTaskContext(Long taskId) {
        DevelopmentTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new com.arpit.agentdev.exception.ResourceNotFoundException("Task", taskId));

        StringBuilder context = new StringBuilder(buildProjectContext(task.getProject().getId()));
        context.append("\nTask details:\n");
        context.append("Title: ").append(task.getTitle()).append('\n');
        context.append("Status: ").append(task.getStatus()).append('\n');
        context.append("Priority: ").append(task.getPriority()).append('\n');
        context.append("Description: ").append(orNone(task.getDescription())).append('\n');
        if (task.getRequirement() != null) {
            context.append("Related requirement: ").append(task.getRequirement().getTitle()).append('\n');
        }
        return context.toString();
    }

    @Transactional(readOnly = true)
    public String buildTaskContext(Long taskId, TaskStatus status, TaskPriority priority) {
        return buildTaskContext(taskId);
    }

    private String orNone(String value) {
        return value == null || value.isBlank() ? "(none)" : value;
    }
}
