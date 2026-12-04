package com.arpit.agentdev.util;

import com.arpit.agentdev.model.DevelopmentTask;
import com.arpit.agentdev.model.Requirement;

import java.util.List;

public final class PromptUtils {

    private PromptUtils() {
    }

    public static String conversationSystemPrompt(String projectName, String context) {
        return """
                You are an expert software engineering assistant working on the project "%s".
                Use the project context below to give accurate, actionable answers.
                Prefer concrete code, clear steps, and highlight trade-offs.

                Project context:
                %s
                """.formatted(projectName, safe(context));
    }

    public static String planningPrompt(String projectName, String description, List<Requirement> requirements, String context) {
        StringBuilder requirementBlock = new StringBuilder();
        if (requirements == null || requirements.isEmpty()) {
            requirementBlock.append("No explicit requirements were provided. Infer sensible requirements from the project description.");
        } else {
            for (Requirement requirement : requirements) {
                requirementBlock.append("- ").append(requirement.getTitle());
                if (requirement.getDescription() != null && !requirement.getDescription().isBlank()) {
                    requirementBlock.append(": ").append(requirement.getDescription());
                }
                requirementBlock.append('\n');
            }
        }

        return """
                Break the following project into an ordered list of concrete development tasks.

                Project: %s
                Description: %s

                Requirements:
                %s

                Additional project context:
                %s

                Respond with a JSON array only, where each element has the shape:
                {"title": "...", "description": "...", "priority": "LOW|MEDIUM|HIGH|CRITICAL", "orderIndex": 1}
                Do not wrap the JSON in markdown fences and do not add commentary.
                """.formatted(projectName, safe(description), requirementBlock, safe(context));
    }

    public static String requirementExtractionPrompt(String projectName, String description) {
        return """
                Extract a structured list of software requirements from the description below.

                Project: %s
                Description: %s

                Respond with a JSON array only, where each element has the shape:
                {"title": "...", "description": "...", "acceptanceCriteria": "...", "priority": "LOW|MEDIUM|HIGH|CRITICAL"}
                Do not wrap the JSON in markdown fences and do not add commentary.
                """.formatted(projectName, safe(description));
    }

    public static String taskExecutionPrompt(DevelopmentTask task, String context) {
        return """
                Implement the following development task.

                Task: %s
                Description: %s
                Priority: %s

                Project context:
                %s

                Provide the implementation details, complete code where relevant, and any commands needed.
                """.formatted(
                task.getTitle(),
                safe(task.getDescription()),
                task.getPriority(),
                safe(context));
    }

    public static String qualityReviewPrompt(DevelopmentTask task) {
        return """
                Review the following completed task and its output for quality.

                Task: %s
                Description: %s
                Result:
                %s

                Assess correctness, completeness, security, and maintainability.
                Return a short summary followed by a list of concrete improvements.
                """.formatted(
                task.getTitle(),
                safe(task.getDescription()),
                safe(task.getResult()));
    }

    public static String extractJson(String raw) {
        if (raw == null) {
            return "";
        }
        String cleaned = raw.trim();
        if (cleaned.startsWith("```")) {
            int firstNewline = cleaned.indexOf('\n');
            if (firstNewline >= 0) {
                cleaned = cleaned.substring(firstNewline + 1);
            }
            int fenceEnd = cleaned.lastIndexOf("```");
            if (fenceEnd >= 0) {
                cleaned = cleaned.substring(0, fenceEnd);
            }
        }
        int arrayStart = cleaned.indexOf('[');
        int objectStart = cleaned.indexOf('{');
        int start;
        if (arrayStart < 0) {
            start = objectStart;
        } else if (objectStart < 0) {
            start = arrayStart;
        } else {
            start = Math.min(arrayStart, objectStart);
        }
        if (start > 0) {
            cleaned = cleaned.substring(start);
        }
        int end = Math.max(cleaned.lastIndexOf(']'), cleaned.lastIndexOf('}'));
        if (end >= 0 && end < cleaned.length() - 1) {
            cleaned = cleaned.substring(0, end + 1);
        }
        return cleaned.trim();
    }

    private static String safe(String value) {
        return value == null || value.isBlank() ? "(none)" : value;
    }
}
