package com.arpit.agentdev.service.ai;

import com.arpit.agentdev.enums.ModelProvider;
import com.arpit.agentdev.exception.AiServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private static final Logger log = LoggerFactory.getLogger(GeminiService.class);

    private final RestClient geminiRestClient;
    private final TokenUsageService tokenUsageService;
    private final String apiKey;
    private final String model;
    private final double temperature;
    private final int maxTokens;

    public GeminiService(RestClient geminiRestClient,
            TokenUsageService tokenUsageService,
            @Value("${app.ai.gemini.api-key:}") String apiKey,
            @Value("${app.ai.gemini.model:gemini-2.0-flash}") String model,
            @Value("${app.ai.temperature:0.7}") double temperature,
            @Value("${app.ai.max-tokens:2048}") int maxTokens) {
        this.geminiRestClient = geminiRestClient;
        this.tokenUsageService = tokenUsageService;
        this.apiKey = apiKey;
        this.model = model;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
    }

    public String generate(String prompt) {
        return generate(null, prompt);
    }

    public String generate(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new AiServiceException("Gemini API key is not configured. Set app.ai.gemini.api-key or GEMINI_API_KEY.");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("contents", List.of(Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", userPrompt)))));
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            body.put("systemInstruction", Map.of(
                    "parts", List.of(Map.of("text", systemPrompt))));
        }
        body.put("generationConfig", Map.of(
                "temperature", temperature,
                "maxOutputTokens", maxTokens));

        try {
            JsonNode response = geminiRestClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1beta/models/{model}:generateContent")
                            .queryParam("key", apiKey)
                            .build(model))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);

            String text = response == null ? null
                    : response.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText(null);

            if (text == null || text.isBlank()) {
                throw new AiServiceException("Gemini returned an empty response");
            }
            tokenUsageService.record(ModelProvider.GEMINI,
                    tokenUsageService.estimateTokens(userPrompt),
                    tokenUsageService.estimateTokens(text));
            return text;
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.warn("Gemini request failed: {}", ex.getMessage());
            throw new AiServiceException("Gemini request failed: " + ex.getMessage(), ex);
        }
    }
}
