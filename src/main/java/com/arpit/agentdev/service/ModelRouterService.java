
package com.arpit.agentdev.service;

import com.arpit.agentdev.model.enums.AiTaskType;
import org.springframework.stereotype.Service;

@Service
public class ModelRouterService {

    // Available Ollama models
    private static final String REASONING_MODEL = "qwen3.5:9b";
    private static final String CODING_MODEL = "qwen2.5-coder:7b";
    private static final String LIGHTWEIGHT_MODEL = "qwen3.5:4b";

    // Select the appropriate model based on task type
    public String selectModel(AiTaskType taskType) {

        if (taskType == null) {
            taskType = AiTaskType.GENERAL_CHAT;
        }

        return switch (taskType) {

            // Complex reasoning tasks
            case REQUIREMENT_ANALYSIS,
                 ARCHITECTURE_PLANNING,
                 TASK_DECOMPOSITION ->
                    REASONING_MODEL;

            // Programming-related tasks
            case CODE_GENERATION,
                 CODE_REVIEW,
                 DEBUGGING ->
                    CODING_MODEL;

            // Lightweight tasks
            case GENERAL_CHAT,
                 SUMMARIZATION ->
                    LIGHTWEIGHT_MODEL;
        };
    }
}
