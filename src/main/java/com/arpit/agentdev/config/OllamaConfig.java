package com.arpit.agentdev.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OllamaConfig {

    private static final Logger log = LoggerFactory.getLogger(OllamaConfig.class);

    @Bean
    public ChatClient ollamaChatClient(ChatModel chatModel,
            @Value("${spring.ai.ollama.chat.options.model:llama3.2}") String model) {
        log.info("Configuring Ollama chat client with model '{}'", model);
        return ChatClient.builder(chatModel).build();
    }
}
