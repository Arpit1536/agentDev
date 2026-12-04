package com.arpit.agentdev.service.ai;

import com.arpit.agentdev.config.AiConfig;
import com.arpit.agentdev.enums.ModelProvider;
import com.arpit.agentdev.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ModelRouterService {

    private static final Logger log = LoggerFactory.getLogger(ModelRouterService.class);

    private final OllamaService ollamaService;
    private final GeminiService geminiService;
    private final AiConfig aiConfig;

    public ModelRouterService(OllamaService ollamaService,
            GeminiService geminiService,
            AiConfig aiConfig) {
        this.ollamaService = ollamaService;
        this.geminiService = geminiService;
        this.aiConfig = aiConfig;
    }

    public String complete(String systemPrompt, String userPrompt) {
        return complete(aiConfig.getDefaultProvider(), systemPrompt, userPrompt);
    }

    public String complete(ModelProvider provider, String systemPrompt, String userPrompt) {
        ModelProvider target = provider != null ? provider : aiConfig.getDefaultProvider();
        try {
            return invoke(target, systemPrompt, userPrompt);
        } catch (AiServiceException primaryFailure) {
            if (!aiConfig.isFallbackEnabled()) {
                throw primaryFailure;
            }
            ModelProvider fallback = target == ModelProvider.OLLAMA ? ModelProvider.GEMINI : ModelProvider.OLLAMA;
            log.warn("{} failed, falling back to {}: {}", target, fallback, primaryFailure.getMessage());
            try {
                return invoke(fallback, systemPrompt, userPrompt);
            } catch (AiServiceException fallbackFailure) {
                throw new AiServiceException("All AI providers failed. Primary (" + target + "): "
                        + primaryFailure.getMessage() + "; fallback (" + fallback + "): "
                        + fallbackFailure.getMessage(), primaryFailure);
            }
        }
    }

    private String invoke(ModelProvider provider, String systemPrompt, String userPrompt) {
        return switch (provider) {
            case OLLAMA -> ollamaService.generate(systemPrompt, userPrompt);
            case GEMINI -> geminiService.generate(systemPrompt, userPrompt);
        };
    }
}
