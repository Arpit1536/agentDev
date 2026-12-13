
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ChatRequest;
import com.arpit.agentdev.dto.response.ChatResponse;
import com.arpit.agentdev.dto.response.TokenUsageResponse;
import com.arpit.agentdev.model.entity.Conversation;
import com.arpit.agentdev.model.enums.AiTaskType;
import com.arpit.agentdev.model.enums.MessageRole;
import com.arpit.agentdev.model.enums.ModelProvider;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AiService {

    private static final Logger log =
            LoggerFactory.getLogger(AiService.class);

    private final ChatClient chatClient;
    private final PromptService promptService;
    private final ModelRouterService modelRouterService;
    private final TokenUsageService tokenUsageService;
    private final ConversationService conversationService;

    // Constructor injection
    public AiService(
            ChatClient.Builder chatClientBuilder,
            PromptService promptService,
            ModelRouterService modelRouterService,
            TokenUsageService tokenUsageService,
            ConversationService conversationService) {

        this.chatClient = chatClientBuilder.build();
        this.promptService = promptService;
        this.modelRouterService = modelRouterService;
        this.tokenUsageService = tokenUsageService;
        this.conversationService = conversationService;
    }

    // Generate AI response
    public ChatResponse generateResponse(ChatRequest request) {

        // Step 1: Determine the task type
        AiTaskType taskType = request.taskType() != null
                ? request.taskType()
                : AiTaskType.GENERAL_CHAT;

        // Step 2: Select the appropriate AI model
        String selectedModel =
                modelRouterService.selectModel(taskType);

        log.info("Received task type: {}", taskType);
        log.info("Selected AI model: {}", selectedModel);

        // Step 3: Select output token limit based on task complexity
        int maxOutputTokens = switch (taskType) {

            case TASK_DECOMPOSITION -> 4500;

            case ARCHITECTURE_PLANNING -> 4000;

            case CODE_GENERATION -> 4500;

            default -> 2500;
        };

        log.info(
                "Maximum output tokens for task {}: {}",
                taskType,
                maxOutputTokens
        );

        // Step 4: Get the appropriate system prompt
        String systemPrompt =
                promptService.getSystemPrompt(taskType);

        // Step 5: Create or retrieve conversation
        Conversation conversation =
                conversationService.getOrCreateConversation(
                        request.conversationId(),
                        request.message()
                );

        UUID conversationId = conversation.getId();

        log.info("Using conversation ID: {}", conversationId);

        // Step 6: Retrieve previous conversation history
        List<com.arpit.agentdev.model.entity.Message> history =
                conversationService.getMessages(conversationId);

        // Step 7: Save the current user message
        conversationService.saveMessage(
                conversationId,
                MessageRole.USER,
                request.message(),
                null,
                taskType,
                null
        );

        // Step 8: Build the AI prompt with conversation history
        List<org.springframework.ai.chat.messages.Message> promptMessages =
                new ArrayList<>();

        // Add system prompt
        promptMessages.add(new SystemMessage(systemPrompt));

        // Add previous messages
        for (com.arpit.agentdev.model.entity.Message message : history) {

            if (message.getRole() == MessageRole.USER) {

                promptMessages.add(
                        new UserMessage(message.getContent())
                );

            } else if (message.getRole() == MessageRole.ASSISTANT) {

                promptMessages.add(
                        new AssistantMessage(message.getContent())
                );
            }
        }

        // Add current user message
        promptMessages.add(new UserMessage(request.message()));

        log.info(
                "Total messages sent to AI: {}",
                promptMessages.size()
        );

        // Step 9: Generate response using selected model
        org.springframework.ai.chat.model.ChatResponse modelResponse =
                chatClient
                        .prompt()
                        .options(
                                OllamaChatOptions.builder()
                                        .model(selectedModel)
                                        .disableThinking()
                                        .numCtx(8192)
                                        .numPredict(maxOutputTokens)
                        )
                        .messages(promptMessages)
                        .call()
                        .chatResponse();

        // Step 10: Extract generated text
        String aiResponse = null;

        if (modelResponse != null
                && modelResponse.getResult() != null
                && modelResponse.getResult().getOutput() != null) {

            aiResponse = modelResponse.getResult()
                    .getOutput()
                    .getText();
        }

        log.info(
                "AI response generated. Response length: {} characters",
                aiResponse != null ? aiResponse.length() : 0
        );

        // Step 11: Extract actual token usage
        TokenUsageResponse tokenUsage =
                tokenUsageService.extractUsage(modelResponse);

        // Step 12: Validate AI response before saving
        if (aiResponse == null || aiResponse.isBlank()) {

            log.error(
                    "AI returned an empty response. Model: {}, Task: {}, Tokens: {}",
                    selectedModel,
                    taskType,
                    tokenUsage != null ? tokenUsage.totalTokens() : 0
            );

            throw new IllegalStateException(
                    "AI generated an empty response. Please retry."
            );
        }

        // Step 13: Save assistant response
        conversationService.saveMessage(
                conversationId,
                MessageRole.ASSISTANT,
                aiResponse,
                selectedModel,
                taskType,
                tokenUsage
        );

        log.info(
                "AI response generated successfully using model: {}",
                selectedModel
        );

        // Step 14: Return structured response
        return new ChatResponse(
                UUID.randomUUID().toString(),
                conversationId,
                aiResponse,
                selectedModel,
                ModelProvider.OLLAMA,
                Instant.now(),
                tokenUsage
        );
    }
}
