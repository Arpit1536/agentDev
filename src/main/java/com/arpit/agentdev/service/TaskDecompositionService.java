
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ChatRequest;
import com.arpit.agentdev.dto.response.ChatResponse;
import com.arpit.agentdev.dto.response.DevelopmentPhaseResponse;
import com.arpit.agentdev.dto.response.DevelopmentTaskResponse;
import com.arpit.agentdev.dto.response.TaskDecompositionPlanResponse;
import com.arpit.agentdev.dto.response.TaskDependencyResponse;

import com.arpit.agentdev.model.entity.ArchitecturePlan;
import com.arpit.agentdev.model.entity.Conversation;
import com.arpit.agentdev.model.entity.DevelopmentPhase;
import com.arpit.agentdev.model.entity.DevelopmentTask;
import com.arpit.agentdev.model.entity.RequirementSession;
import com.arpit.agentdev.model.entity.TaskDecompositionPlan;
import com.arpit.agentdev.model.entity.TaskDependency;

import com.arpit.agentdev.model.enums.ArchitecturePlanStatus;
import com.arpit.agentdev.model.enums.AiTaskType;
import com.arpit.agentdev.model.enums.DevelopmentTaskStatus;
import com.arpit.agentdev.model.enums.TaskComplexity;
import com.arpit.agentdev.model.enums.TaskDecompositionStatus;
import com.arpit.agentdev.model.enums.TaskPriority;

import com.arpit.agentdev.repository.ArchitecturePlanRepository;
import com.arpit.agentdev.repository.ConversationRepository;
import com.arpit.agentdev.repository.DevelopmentPhaseRepository;
import com.arpit.agentdev.repository.DevelopmentTaskRepository;
import com.arpit.agentdev.repository.RequirementSessionRepository;
import com.arpit.agentdev.repository.TaskDecompositionPlanRepository;
import com.arpit.agentdev.repository.TaskDependencyRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

@Service
public class TaskDecompositionService {

    private final AiService aiService;
    private final ArchitecturePlanRepository architecturePlanRepository;
    private final RequirementSessionRepository requirementSessionRepository;
    private final ConversationRepository conversationRepository;
    private final TaskDecompositionPlanRepository planRepository;
    private final DevelopmentPhaseRepository phaseRepository;
    private final DevelopmentTaskRepository taskRepository;
    private final TaskDependencyRepository dependencyRepository;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    public TaskDecompositionService(
            AiService aiService,
            ArchitecturePlanRepository architecturePlanRepository,
            RequirementSessionRepository requirementSessionRepository,
            ConversationRepository conversationRepository,
            TaskDecompositionPlanRepository planRepository,
            DevelopmentPhaseRepository phaseRepository,
            DevelopmentTaskRepository taskRepository,
            TaskDependencyRepository dependencyRepository,
            ObjectMapper objectMapper,
            TransactionTemplate transactionTemplate
    ) {
        this.aiService = aiService;
        this.architecturePlanRepository = architecturePlanRepository;
        this.requirementSessionRepository = requirementSessionRepository;
        this.conversationRepository = conversationRepository;
        this.planRepository = planRepository;
        this.phaseRepository = phaseRepository;
        this.taskRepository = taskRepository;
        this.dependencyRepository = dependencyRepository;
        this.objectMapper = objectMapper;
        this.transactionTemplate = transactionTemplate;
    }

    // ---------------------------------------------------------
    // 1. GENERATE TASK DECOMPOSITION
    // ---------------------------------------------------------

    public TaskDecompositionPlanResponse generateTaskDecomposition(
            UUID architecturePlanId
    ) {

        ArchitecturePlan architecturePlan =
                architecturePlanRepository.findById(architecturePlanId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Architecture plan not found"
                                )
                        );

        if (architecturePlan.getStatus()
                != ArchitecturePlanStatus.APPROVED) {

            throw new IllegalStateException(
                    "Architecture plan must be approved before task decomposition"
            );
        }

        String architectureContent =
                architecturePlan.getArchitectureContent();

        if (architectureContent == null
                || architectureContent.isBlank()) {

            throw new IllegalStateException(
                    "Architecture content is empty"
            );
        }

        String prompt =
                buildTaskDecompositionPrompt(architectureContent);

        // Retrieve project ID through the architecture plan.
        UUID projectId = getProjectId(architecturePlanId);

        ChatRequest request = new ChatRequest(
                prompt,
                AiTaskType.TASK_DECOMPOSITION,
                null,
                projectId
        );

        ChatResponse aiResponse =
                aiService.generateResponse(request);

        if (aiResponse == null
                || aiResponse.response() == null
                || aiResponse.response().isBlank()) {

            throw new IllegalStateException(
                    "AI returned an empty task decomposition response"
            );
        }

        JsonNode root = parseJson(aiResponse.response());

        ParsedPlan parsedPlan = parseAndValidatePlan(root);

        return transactionTemplate.execute(status ->
                savePlan(architecturePlanId, parsedPlan)
        );
    }

    // ---------------------------------------------------------
    // 2. RETRIEVE PROJECT ID
    // ---------------------------------------------------------

    private UUID getProjectId(UUID architecturePlanId) {

        ArchitecturePlan architecturePlan =
                architecturePlanRepository.findById(architecturePlanId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Architecture plan not found"
                                )
                        );

        RequirementSession requirementSession =
                requirementSessionRepository.findById(
                        architecturePlan.getRequirementSessionId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Requirement session not found"
                        )
                );

        Conversation conversation =
                conversationRepository.findById(
                        requirementSession.getConversationId()
                ).orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conversation not found"
                        )
                );

        return conversation.getProjectId();
    }

    // ---------------------------------------------------------
    // 3. BUILD AI PROMPT
    // ---------------------------------------------------------


    private String buildTaskDecompositionPrompt(String architectureContent) {

        return """
            You are AgentDev's Task Decomposition Engine.

            Convert the approved software architecture into a practical,
            executable development plan.

            APPROVED ARCHITECTURE:
            %s

            TASK DECOMPOSITION RULES:

            1. Create 3 to 5 logical development phases.
            2. Each phase should contain 3 to 5 actionable tasks.
            3. Keep the total number of tasks between 10 and 20.
            4. Arrange phases and tasks in implementation order.
            5. Include relevant backend, frontend, database, testing,
               security, deployment and documentation work.
            6. Follow the approved architecture and technologies.
            7. Do not invent unnecessary features.
            8. Avoid duplicate or overly broad tasks.
            9. Each task must be independently understandable.
            10. Keep task descriptions concise (maximum 2 sentences).
            11. Estimate realistic implementation hours.
            12. Use unique task keys: P1-T1, P1-T2, P2-T1, etc.
            13. Dependencies must reference existing task keys.
            14. Tasks without prerequisites must have an empty dependsOn array.
            15. Do not create circular dependencies.

            PRIORITY VALUES:
            LOW, MEDIUM, HIGH, CRITICAL

            COMPLEXITY VALUES:
            LOW, MEDIUM, HIGH

            OUTPUT REQUIREMENTS:

            Return ONLY valid JSON.
            Do not use Markdown code fences.
            Do not include explanations outside JSON.
            Include every field in the schema.
            Keep all descriptions concise.
            Do not generate excessively detailed explanations.

            REQUIRED JSON STRUCTURE:

            {
              "planSummary": "Brief summary of the development plan",
              "phases": [
                {
                  "name": "Phase name",
                  "description": "Brief phase objective",
                  "phaseOrder": 1,
                  "tasks": [
                    {
                      "taskKey": "P1-T1",
                      "title": "Task title",
                      "description": "Concise implementation instructions",
                      "taskOrder": 1,
                      "priority": "HIGH",
                      "complexity": "MEDIUM",
                      "estimatedHours": 5.0,
                      "dependsOn": []
                    }
                  ]
                }
              ]
            }

            FINAL VALIDATION:

            - Return a complete JSON object.
            - Include at least one phase and one task.
            - Use numeric values for phaseOrder, taskOrder and estimatedHours.
            - Ensure task keys are unique.
            - Ensure dependency references exist.
            - Ensure dependencies are acyclic.
            - Do not exceed 5 phases or 5 tasks per phase.
            """.formatted(architectureContent);
    }


    // ---------------------------------------------------------
    // 4. PARSE AI JSON
    // ---------------------------------------------------------

    private JsonNode parseJson(String response) {

        String cleaned = response.trim();

        if (cleaned.startsWith("```")) {

            cleaned = cleaned.replaceAll(
                    "^```(?:json)?\\s*",
                    ""
            );

            cleaned = cleaned.replaceAll(
                    "\\s*```$",
                    ""
            );
        }

        try {

            JsonNode root = objectMapper.readTree(cleaned);

            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException(
                        "AI response must be a JSON object"
                );
            }

            return root;

        } catch (Exception exception) {

            throw new IllegalArgumentException(
                    "Unable to parse task decomposition JSON: "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    // ---------------------------------------------------------
    // 5. VALIDATE AND PARSE PLAN
    // ---------------------------------------------------------

    private ParsedPlan parseAndValidatePlan(JsonNode root) {

        String planSummary =
                requiredText(root, "planSummary");

        JsonNode phasesNode = root.get("phases");

        if (phasesNode == null
                || !phasesNode.isArray()
                || phasesNode.isEmpty()) {

            throw new IllegalArgumentException(
                    "The plan must contain at least one phase"
            );
        }

        List<ParsedPhase> phases = new ArrayList<>();

        Map<String, ParsedTask> tasksByKey =
                new LinkedHashMap<>();

        Set<Integer> phaseOrders = new HashSet<>();

        for (JsonNode phaseNode : phasesNode) {

            String name = requiredText(phaseNode, "name");

            String description =
                    requiredText(phaseNode, "description");

            int phaseOrder = requiredPositiveInteger(
                    phaseNode,
                    "phaseOrder"
            );

            if (!phaseOrders.add(phaseOrder)) {

                throw new IllegalArgumentException(
                        "Duplicate phaseOrder: " + phaseOrder
                );
            }

            JsonNode tasksNode = phaseNode.get("tasks");

            if (tasksNode == null
                    || !tasksNode.isArray()
                    || tasksNode.isEmpty()) {

                throw new IllegalArgumentException(
                        "Every phase must contain at least one task"
                );
            }

            List<ParsedTask> phaseTasks = new ArrayList<>();

            Set<Integer> taskOrders = new HashSet<>();

            for (JsonNode taskNode : tasksNode) {

                String taskKey =
                        requiredText(taskNode, "taskKey");

                String title =
                        requiredText(taskNode, "title");

                String taskDescription =
                        requiredText(taskNode, "description");

                int taskOrder = requiredPositiveInteger(
                        taskNode,
                        "taskOrder"
                );

                if (!taskOrders.add(taskOrder)) {

                    throw new IllegalArgumentException(
                            "Duplicate taskOrder in phase "
                                    + phaseOrder + ": " + taskOrder
                    );
                }

                TaskPriority priority = parseEnum(
                        TaskPriority.class,
                        requiredText(taskNode, "priority"),
                        "priority"
                );

                TaskComplexity complexity = parseEnum(
                        TaskComplexity.class,
                        requiredText(taskNode, "complexity"),
                        "complexity"
                );

                double estimatedHours =
                        requiredNonNegativeDouble(
                                taskNode,
                                "estimatedHours"
                        );

                JsonNode dependenciesNode =
                        taskNode.get("dependsOn");

                if (dependenciesNode == null
                        || !dependenciesNode.isArray()) {

                    throw new IllegalArgumentException(
                            "dependsOn must be an array for task "
                                    + taskKey
                    );
                }

                List<String> dependsOn = new ArrayList<>();

                for (JsonNode dependency : dependenciesNode) {

                    if (!dependency.isTextual()
                            || dependency.asString().isBlank()) {

                        throw new IllegalArgumentException(
                                "Invalid dependency key in task "
                                        + taskKey
                        );
                    }

                    String dependencyKey =
                            dependency.asString().trim();

                    if (dependsOn.contains(dependencyKey)) {

                        throw new IllegalArgumentException(
                                "Duplicate dependency "
                                        + dependencyKey
                                        + " in task " + taskKey
                        );
                    }

                    dependsOn.add(dependencyKey);
                }

                ParsedTask task = new ParsedTask(
                        taskKey,
                        title,
                        taskDescription,
                        taskOrder,
                        priority,
                        complexity,
                        estimatedHours,
                        dependsOn
                );

                if (tasksByKey.putIfAbsent(taskKey, task) != null) {

                    throw new IllegalArgumentException(
                            "Duplicate taskKey: " + taskKey
                    );
                }

                phaseTasks.add(task);
            }

            phases.add(new ParsedPhase(
                    name,
                    description,
                    phaseOrder,
                    phaseTasks
            ));
        }

        // Validate dependency references.
        validateDependencyReferences(tasksByKey);

        // Detect cycles before any database writes.
        validateNoCycles(tasksByKey);

        return new ParsedPlan(planSummary, phases);
    }

    // ---------------------------------------------------------
    // 6. DEPENDENCY REFERENCE VALIDATION
    // ---------------------------------------------------------

    private void validateDependencyReferences(
            Map<String, ParsedTask> tasksByKey
    ) {

        for (ParsedTask task : tasksByKey.values()) {

            for (String dependencyKey : task.dependsOn()) {

                if (!tasksByKey.containsKey(dependencyKey)) {

                    throw new IllegalArgumentException(
                            "Task " + task.taskKey()
                                    + " depends on unknown task "
                                    + dependencyKey
                    );
                }

                if (task.taskKey().equals(dependencyKey)) {

                    throw new IllegalArgumentException(
                            "Task cannot depend on itself: "
                                    + task.taskKey()
                    );
                }
            }
        }
    }

    // ---------------------------------------------------------
    // 7. CYCLE DETECTION USING KAHN'S ALGORITHM
    // ---------------------------------------------------------

    private void validateNoCycles(
            Map<String, ParsedTask> tasksByKey
    ) {

        Map<String, Integer> inDegree = new HashMap<>();

        Map<String, List<String>> adjacencyList =
                new HashMap<>();

        // Initialize graph.
        for (String taskKey : tasksByKey.keySet()) {

            inDegree.put(taskKey, 0);

            adjacencyList.put(
                    taskKey,
                    new ArrayList<>()
            );
        }

        /*
         * If A depends on B:
         *
         * B must be completed before A.
         *
         * Graph edge:
         * B -> A
         */

        for (ParsedTask task : tasksByKey.values()) {

            for (String prerequisite : task.dependsOn()) {

                adjacencyList.get(prerequisite)
                        .add(task.taskKey());

                inDegree.put(
                        task.taskKey(),
                        inDegree.get(task.taskKey()) + 1
                );
            }
        }

        // Start with tasks having zero prerequisites.
        Queue<String> queue = new LinkedList<>();

        for (Map.Entry<String, Integer> entry :
                inDegree.entrySet()) {

            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        int processedTasks = 0;

        while (!queue.isEmpty()) {

            String currentTask = queue.poll();

            processedTasks++;

            for (String dependentTask :
                    adjacencyList.get(currentTask)) {

                int updatedDegree =
                        inDegree.get(dependentTask) - 1;

                inDegree.put(
                        dependentTask,
                        updatedDegree
                );

                if (updatedDegree == 0) {
                    queue.add(dependentTask);
                }
            }
        }

        // Remaining tasks indicate a circular dependency.
        if (processedTasks != tasksByKey.size()) {

            List<String> cycleInvolvedTasks =
                    new ArrayList<>();

            for (Map.Entry<String, Integer> entry :
                    inDegree.entrySet()) {

                if (entry.getValue() > 0) {
                    cycleInvolvedTasks.add(entry.getKey());
                }
            }

            throw new IllegalArgumentException(
                    "Circular task dependencies detected. "
                            + "Affected tasks: " + cycleInvolvedTasks
            );
        }
    }

    // ---------------------------------------------------------
    // 8. SAVE PLAN, PHASES, TASKS AND DEPENDENCIES
    // ---------------------------------------------------------

    private TaskDecompositionPlanResponse savePlan(
            UUID architecturePlanId,
            ParsedPlan parsedPlan
    ) {

        TaskDecompositionPlan plan =
                new TaskDecompositionPlan(architecturePlanId);

        plan.setPlanSummary(parsedPlan.planSummary());

        plan.setStatus(TaskDecompositionStatus.GENERATED);

        plan = planRepository.saveAndFlush(plan);

        Map<String, UUID> taskIds = new HashMap<>();

        Map<String, DevelopmentTask> savedTasks =
                new HashMap<>();

        Map<String, List<TaskDependency>> savedDependencies =
                new HashMap<>();

        List<DevelopmentPhase> savedPhases =
                new ArrayList<>();

        // First save all phases and tasks.
        for (ParsedPhase parsedPhase : parsedPlan.phases()) {

            DevelopmentPhase phase = new DevelopmentPhase(
                    plan.getId(),
                    parsedPhase.name(),
                    parsedPhase.phaseOrder()
            );

            phase.setDescription(parsedPhase.description());

            phase = phaseRepository.saveAndFlush(phase);

            savedPhases.add(phase);

            for (ParsedTask parsedTask : parsedPhase.tasks()) {

                DevelopmentTask task = new DevelopmentTask(
                        phase.getId(),
                        parsedTask.title(),
                        parsedTask.taskOrder()
                );

                task.setDescription(parsedTask.description());

                task.setPriority(parsedTask.priority());

                task.setComplexity(parsedTask.complexity());

                task.setStatus(
                        DevelopmentTaskStatus.NOT_STARTED
                );

                task.setEstimatedHours(
                        parsedTask.estimatedHours()
                );

                task = taskRepository.saveAndFlush(task);

                taskIds.put(
                        parsedTask.taskKey(),
                        task.getId()
                );

                savedTasks.put(
                        parsedTask.taskKey(),
                        task
                );
            }
        }

        // Save dependencies using actual database UUIDs.
        for (ParsedPhase parsedPhase : parsedPlan.phases()) {

            for (ParsedTask parsedTask : parsedPhase.tasks()) {

                UUID dependentTaskId =
                        taskIds.get(parsedTask.taskKey());

                for (String prerequisiteKey :
                        parsedTask.dependsOn()) {

                    UUID prerequisiteTaskId =
                            taskIds.get(prerequisiteKey);

                    TaskDependency dependency =
                            new TaskDependency(
                                    dependentTaskId,
                                    prerequisiteTaskId
                            );

                    dependency =
                            dependencyRepository.saveAndFlush(
                                    dependency
                            );

                    savedDependencies
                            .computeIfAbsent(
                                    parsedTask.taskKey(),
                                    key -> new ArrayList<>()
                            )
                            .add(dependency);
                }
            }
        }

        return buildPlanResponse(
                plan,
                savedPhases,
                parsedPlan.phases(),
                savedTasks,
                savedDependencies
        );
    }

    // ---------------------------------------------------------
    // 9. BUILD RESPONSE DTO
    // ---------------------------------------------------------

    private TaskDecompositionPlanResponse buildPlanResponse(
            TaskDecompositionPlan plan,
            List<DevelopmentPhase> savedPhases,
            List<ParsedPhase> parsedPhases,
            Map<String, DevelopmentTask> savedTasks,
            Map<String, List<TaskDependency>> savedDependencies
    ) {

        List<DevelopmentPhaseResponse> phaseResponses =
                new ArrayList<>();

        for (int i = 0; i < savedPhases.size(); i++) {

            DevelopmentPhase phase = savedPhases.get(i);

            ParsedPhase parsedPhase = parsedPhases.get(i);

            List<DevelopmentTaskResponse> taskResponses =
                    new ArrayList<>();

            for (ParsedTask parsedTask : parsedPhase.tasks()) {

                DevelopmentTask task =
                        savedTasks.get(parsedTask.taskKey());

                // Build dependency DTOs from saved database records.
                List<TaskDependencyResponse> dependencyResponses =
                        savedDependencies
                                .getOrDefault(
                                        parsedTask.taskKey(),
                                        List.of()
                                )
                                .stream()
                                .map(dependency ->
                                        new TaskDependencyResponse(
                                                dependency.getId(),
                                                dependency.getTaskId(),
                                                dependency.getDependsOnTaskId(),
                                                dependency.getCreatedAt()
                                        )
                                )
                                .toList();

                taskResponses.add(
                        new DevelopmentTaskResponse(
                                task.getId(),
                                task.getPhaseId(),
                                task.getTitle(),
                                task.getDescription(),
                                task.getTaskOrder(),
                                task.getPriority(),
                                task.getComplexity(),
                                task.getStatus(),
                                task.getEstimatedHours(),
                                dependencyResponses,
                                task.getCreatedAt(),
                                task.getUpdatedAt()
                        )
                );
            }

            phaseResponses.add(
                    new DevelopmentPhaseResponse(
                            phase.getId(),
                            phase.getPlanId(),
                            phase.getName(),
                            phase.getDescription(),
                            phase.getPhaseOrder(),
                            taskResponses,
                            phase.getCreatedAt()
                    )
            );
        }

        return new TaskDecompositionPlanResponse(
                plan.getId(),
                plan.getArchitecturePlanId(),
                plan.getPlanSummary(),
                plan.getStatus(),
                phaseResponses,
                plan.getCreatedAt(),
                plan.getUpdatedAt()
        );
    }

    // ---------------------------------------------------------
    // 10. JSON VALIDATION HELPERS
    // ---------------------------------------------------------

    private String requiredText(
            JsonNode node,
            String field
    ) {

        JsonNode value = node.get(field);

        if (value == null
                || !value.isTextual()
                || value.asString().isBlank()) {

            throw new IllegalArgumentException(
                    "Missing or invalid field: " + field
            );
        }

        return value.asString().trim();
    }

    private int requiredPositiveInteger(
            JsonNode node,
            String field
    ) {

        JsonNode value = node.get(field);

        if (value == null
                || !value.isIntegralNumber()
                || !value.canConvertToInt()
                || value.asInt() <= 0) {

            throw new IllegalArgumentException(
                    field + " must be a positive integer"
            );
        }

        return value.asInt();
    }

    private double requiredNonNegativeDouble(
            JsonNode node,
            String field
    ) {

        JsonNode value = node.get(field);

        if (value == null
                || !value.isNumber()
                || !Double.isFinite(value.asDouble())
                || value.asDouble() < 0) {

            throw new IllegalArgumentException(
                    field + " must be a non-negative number"
            );
        }

        return value.asDouble();
    }

    private <E extends Enum<E>> E parseEnum(
            Class<E> enumType,
            String value,
            String field
    ) {

        try {

            return Enum.valueOf(
                    enumType,
                    value.toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException exception) {

            throw new IllegalArgumentException(
                    "Invalid " + field + " value: " + value
            );
        }
    }

    // ---------------------------------------------------------
    // 11. INTERNAL RECORDS
    // ---------------------------------------------------------

    private record ParsedPlan(
            String planSummary,
            List<ParsedPhase> phases
    ) {}

    private record ParsedPhase(
            String name,
            String description,
            int phaseOrder,
            List<ParsedTask> tasks
    ) {}

    private record ParsedTask(
            String taskKey,
            String title,
            String description,
            int taskOrder,
            TaskPriority priority,
            TaskComplexity complexity,
            double estimatedHours,
            List<String> dependsOn
    ) {}

    // ---------------------------------------------------------
    // 12. GET PLAN BY ID
    // ---------------------------------------------------------

    public TaskDecompositionPlanResponse getPlan(UUID planId) {

        TaskDecompositionPlan plan =
                planRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Task decomposition plan not found"
                                )
                        );

        return loadPlanResponse(plan);
    }

    // ---------------------------------------------------------
    // 13. GET LATEST PLAN BY ARCHITECTURE PLAN ID
    // ---------------------------------------------------------

    public TaskDecompositionPlanResponse getLatestPlanByArchitecture(
            UUID architecturePlanId
    ) {

        TaskDecompositionPlan plan =
                planRepository
                        .findFirstByArchitecturePlanIdOrderByCreatedAtDesc(
                                architecturePlanId
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "No task decomposition plan found for this architecture"
                                )
                        );

        return loadPlanResponse(plan);
    }

    // ---------------------------------------------------------
    // 14. APPROVE PLAN
    // ---------------------------------------------------------

    public TaskDecompositionPlanResponse approvePlan(UUID planId) {

        TaskDecompositionPlan plan =
                planRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Task decomposition plan not found"
                                )
                        );

        if (plan.getStatus() != TaskDecompositionStatus.GENERATED) {
            throw new IllegalStateException(
                    "Only generated plans can be approved"
            );
        }

        plan.setStatus(TaskDecompositionStatus.APPROVED);

        plan = planRepository.save(plan);

        return loadPlanResponse(plan);
    }

    // ---------------------------------------------------------
    // 15. REJECT PLAN
    // ---------------------------------------------------------

    public TaskDecompositionPlanResponse rejectPlan(UUID planId) {

        TaskDecompositionPlan plan =
                planRepository.findById(planId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Task decomposition plan not found"
                                )
                        );

        if (plan.getStatus() != TaskDecompositionStatus.GENERATED) {
            throw new IllegalStateException(
                    "Only generated plans can be rejected"
            );
        }

        plan.setStatus(TaskDecompositionStatus.REJECTED);

        plan = planRepository.save(plan);

        return loadPlanResponse(plan);
    }

    // ---------------------------------------------------------
    // 16. LOAD COMPLETE PLAN RESPONSE FROM DATABASE
    // ---------------------------------------------------------

    private TaskDecompositionPlanResponse loadPlanResponse(
            TaskDecompositionPlan plan
    ) {

        List<DevelopmentPhase> phases =
                phaseRepository.findByPlanIdOrderByPhaseOrderAsc(
                        plan.getId()
                );

        List<DevelopmentPhaseResponse> phaseResponses =
                new ArrayList<>();

        for (DevelopmentPhase phase : phases) {

            List<DevelopmentTask> tasks =
                    taskRepository.findByPhaseIdOrderByTaskOrderAsc(
                            phase.getId()
                    );

            List<DevelopmentTaskResponse> taskResponses =
                    new ArrayList<>();

            for (DevelopmentTask task : tasks) {

                List<TaskDependencyResponse> dependencies =
                        dependencyRepository.findByTaskId(task.getId())
                                .stream()
                                .map(dependency ->
                                        new TaskDependencyResponse(
                                                dependency.getId(),
                                                dependency.getTaskId(),
                                                dependency.getDependsOnTaskId(),
                                                dependency.getCreatedAt()
                                        )
                                )
                                .toList();

                taskResponses.add(
                        new DevelopmentTaskResponse(
                                task.getId(),
                                task.getPhaseId(),
                                task.getTitle(),
                                task.getDescription(),
                                task.getTaskOrder(),
                                task.getPriority(),
                                task.getComplexity(),
                                task.getStatus(),
                                task.getEstimatedHours(),
                                dependencies,
                                task.getCreatedAt(),
                                task.getUpdatedAt()
                        )
                );
            }

            phaseResponses.add(
                    new DevelopmentPhaseResponse(
                            phase.getId(),
                            phase.getPlanId(),
                            phase.getName(),
                            phase.getDescription(),
                            phase.getPhaseOrder(),
                            taskResponses,
                            phase.getCreatedAt()
                    )
            );
        }

        return new TaskDecompositionPlanResponse(
                plan.getId(),
                plan.getArchitecturePlanId(),
                plan.getPlanSummary(),
                plan.getStatus(),
                phaseResponses,
                plan.getCreatedAt(),
                plan.getUpdatedAt()
        );
    }
}
