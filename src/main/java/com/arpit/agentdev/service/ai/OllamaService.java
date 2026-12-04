package com.arpit.agentdev.service.ai;

import com.arpit.agentdev.enums.ModelProvider;
import com.arpit.agentdev.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class OllamaService {

    private static final Logger log = LoggerFactory.getLogger(OllamaService.class);

    private final ChatClient chatClient;
    private final TokenUsageService tokenUsageService;

    public OllamaService(@Qualifier("ollamaChatClient") ChatClient chatClient,
            TokenUsageService tokenUsageService) {
        this.chatClient = chatClient;
        this.tokenUsageService = tokenUsageService;
    }

    public String generate(String prompt) {
        return generate(null, prompt);
    }

    public String generate(String systemPrompt, String userPrompt) {
        try {
            String response = systemPrompt == null || systemPrompt.isBlank()
                    ? chatClient.prompt().user(userPrompt).call().content()
                    : chatClient.prompt().system(systemPrompt).user(userPrompt).call().content();

            if (response == null || response.isBlank()) {
                throw new AiServiceException("Ollama returned an empty response");
            }
            tokenUsageService.record(ModelProvider.OLLAMA,
                    tokenUsageService.estimateTokens(userPrompt),
                    tokenUsageService.estimateTokens(response));
            return response;
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("Ollama request failed: {}", ex.getMessage());
            throw new AiServiceException("Ollama request failed: " + ex.getMessage(), ex);
        }
    }

    public boolean isAvailable() {
        try {
            String response = chatClient.prompt().user("ping").call().content();
            return response != null && !response.isBlank();
        } catch (Exception ex) {
            log.debug("Ollama health check failed: {}", ex.getMessage());
            return false;
        }
    }
}
