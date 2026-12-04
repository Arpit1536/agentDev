package com.arpit.agentdev.service.ai;

import com.arpit.agentdev.enums.ModelProvider;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TokenUsageService {

    private final Map<ModelProvider, AtomicLong> promptTokens = new ConcurrentHashMap<>();
    private final Map<ModelProvider, AtomicLong> completionTokens = new ConcurrentHashMap<>();

    public void record(ModelProvider provider, long prompt, long completion) {
        promptTokens.computeIfAbsent(provider, key -> new AtomicLong()).addAndGet(Math.max(0, prompt));
        completionTokens.computeIfAbsent(provider, key -> new AtomicLong()).addAndGet(Math.max(0, completion));
    }

    public long estimateTokens(String text) {
        return text == null || text.isBlank() ? 0 : Math.max(1, text.length() / 4L);
    }

    public Map<String, Object> getUsage() {
        Map<String, Object> usage = new LinkedHashMap<>();
        for (ModelProvider provider : ModelProvider.values()) {
            long prompt = promptTokens.getOrDefault(provider, new AtomicLong()).get();
            long completion = completionTokens.getOrDefault(provider, new AtomicLong()).get();
            Map<String, Object> providerUsage = new LinkedHashMap<>();
            providerUsage.put("promptTokens", prompt);
            providerUsage.put("completionTokens", completion);
            providerUsage.put("totalTokens", prompt + completion);
            usage.put(provider.name(), providerUsage);
        }
        return usage;
    }

    public void reset() {
        promptTokens.clear();
        completionTokens.clear();
    }
}
