package com.arpit.agentdev.controller;

//purpose of this controller to do route mapping for all
// AI interactions and model responses

import com.arpit.agentdev.dto.request.ChatRequest;
import com.arpit.agentdev.dto.response.ChatResponse;
import com.arpit.agentdev.service.AiService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {



    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }


    @PostMapping("/chat")//->Send a prompt to the AI and receive a response.
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return aiService.generateResponse(request);
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    //->	Generate a response progressively using Server-Sent Events (SSE).
    public SseEmitter stream(@RequestParam String message) {

        SseEmitter emitter = new SseEmitter(30000L);

        try {
            emitter.send(SseEmitter.event()
                    .name("message")
                    .data("Streaming endpoint configured. AI integration pending."));

            emitter.complete();

        } catch (IOException e) {
            emitter.completeWithError(e);
        }

        return emitter;
    }


    @GetMapping("/models")//->	Retrieve the available AI models and their capabilities.
    public List<Map<String, String>> getModels() {

        return List.of(
                Map.of("name", "qwen3.5:9b", "capability", "GENERAL_REASONING"),
                Map.of("name", "qwen2.5-coder:7b", "capability", "CODE_GENERATION"),
                Map.of("name", "qwen3.5:4b", "capability", "LIGHTWEIGHT_TASKS"),
                Map.of("name", "embeddinggemma", "capability", "EMBEDDINGS")
        );
    }


    @GetMapping("/models/active")//-> 	Identify the currently configured or active model.
    public Map<String, String> getActiveModel() {

        return Map.of(
                "status", "NOT_CONFIGURED",
                "message", "Model routing has not been implemented yet."
        );
    }


    @GetMapping("/health")// -> Check the connectivity and availability of AI providers.
    public Map<String, String> health() {

        return Map.of(
                "ollama", "NOT_CHECKED",
                "gemini", "NOT_CONFIGURED",
                "groq", "NOT_CONFIGURED"
        );
    }

}