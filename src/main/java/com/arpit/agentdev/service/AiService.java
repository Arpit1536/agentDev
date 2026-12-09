
package com.arpit.agentdev.service;

import com.arpit.agentdev.dto.request.ChatRequest;
import com.arpit.agentdev.dto.response.ChatResponse;
import com.arpit.agentdev.dto.response.TokenUsageResponse;
import com.arpit.agentdev.model.enums.ModelProvider;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.UUID;

@Service
public class AiService {

    private static final Logger log =
            LoggerFactory.getLogger(AiService.class);

    private final ChatClient chatClient;
    private final PromptService promptService;
    private final ModelRouterService modelRouterService;
    private final TokenUsageService tokenUsageService;

    // Constructor injection
    public AiService(
            ChatClient.Builder chatClientBuilder,
            PromptService promptService,
            ModelRouterService modelRouterService,
            TokenUsageService tokenUsageService) {

        this.chatClient = chatClientBuilder.build();
        this.promptService = promptService;
        this.modelRouterService = modelRouterService;
        this.tokenUsageService = tokenUsageService;
    }

    // Generate AI response
    public ChatResponse generateResponse(ChatRequest request) {

        // Step 1: Select the appropriate AI model
        String selectedModel =
                modelRouterService.selectModel(request.taskType());

        log.info("Received task type: {}", request.taskType());
        log.info("Selected AI model: {}", selectedModel);

        // Step 2: Get the appropriate system prompt
        String systemPrompt =
                promptService.getSystemPrompt(request.taskType());

        // Step 3: Generate response and capture metadata
        org.springframework.ai.chat.model.ChatResponse modelResponse =
                chatClient
                        .prompt()
                        .options(
                                OllamaChatOptions.builder()
                                        .model(selectedModel)
                        )
                        .system(systemPrompt)
                        .user(request.message())
                        .call()
                        .chatResponse();

        // Step 4: Extract generated text
        String aiResponse = modelResponse.getResult()
                .getOutput()
                .getText();

        // Step 5: Extract actual token usage
        TokenUsageResponse tokenUsage =
                tokenUsageService.extractUsage(modelResponse);

        log.info("AI response generated successfully using model: {}",
                selectedModel);

        // Step 6: Return structured response
        return new ChatResponse(
                UUID.randomUUID().toString(),
                aiResponse,
                selectedModel,
                ModelProvider.OLLAMA,
                Instant.now(),
                tokenUsage
        );
    }
}
