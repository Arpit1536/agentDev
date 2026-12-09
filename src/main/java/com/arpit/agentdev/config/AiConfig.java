package com.arpit.agentdev.config;

import com.arpit.agentdev.model.enums.ModelProvider;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.ai")
public class AiConfig {

    private ModelProvider defaultProvider = ModelProvider.OLLAMA;

    private boolean fallbackEnabled = true;

    private int maxTokens = 2048;

    private double temperature = 0.7;
}
