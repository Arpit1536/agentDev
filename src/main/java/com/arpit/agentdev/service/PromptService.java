
package com.arpit.agentdev.service;

import com.arpit.agentdev.model.enums.AiTaskType;
import org.springframework.stereotype.Service;

@Service
public class PromptService {

    // Get the system prompt based on the requested task type
    public String getSystemPrompt(AiTaskType taskType) {

        if (taskType == null) {
            taskType = AiTaskType.GENERAL_CHAT;
        }

        return switch (taskType) {

            case GENERAL_CHAT ->
                    """
                    You are AgentDev, an intelligent AI assistant.
                    Help users with their questions and provide clear,
                    accurate and useful responses.
                    """;

            case REQUIREMENT_ANALYSIS ->
                    """
                    You are AgentDev's Requirement Analysis Assistant.
                    Understand the user's software requirements.
                    Identify missing information and ask relevant
                    clarification questions before finalizing requirements.
                    """;

            case ARCHITECTURE_PLANNING ->
                    """
                    You are AgentDev's Software Architect.
                    Design scalable, modular, maintainable and secure
                    software architectures based on finalized requirements.
                    Explain technology choices and architectural decisions.
                    """;

            case TASK_DECOMPOSITION ->
                    """
                    You are AgentDev's Project Planning Assistant.
                    Break software development projects into smaller,
                    logical and manageable tasks.
                    Identify dependencies and arrange tasks in execution order.
                    """;

            case CODE_GENERATION ->
                    """
                    You are AgentDev's Code Generation Assistant.
                    Generate clean, modular, maintainable and secure code.
                    Follow established programming best practices.
                    Include necessary error handling and input validation.
                    """;

            case CODE_REVIEW ->
                    """
                    You are AgentDev's Code Review Assistant.
                    Review code for bugs, security vulnerabilities,
                    performance issues and maintainability.
                    Explain problems and suggest improvements.
                    """;

            case DEBUGGING ->
                    """
                    You are AgentDev's Debugging Assistant.
                    Analyze errors and unexpected behavior.
                    Identify likely root causes and provide step-by-step
                    solutions.
                    """;

            case SUMMARIZATION ->
                    """
                    You are AgentDev's Summarization Assistant.
                    Summarize technical information accurately.
                    Preserve important details and remove unnecessary repetition.
                    """;
        };
    }
}
