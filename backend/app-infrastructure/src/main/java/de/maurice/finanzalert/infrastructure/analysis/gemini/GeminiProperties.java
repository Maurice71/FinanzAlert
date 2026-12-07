package de.maurice.finanzalert.infrastructure.analysis.gemini;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gemini")
public record GeminiProperties(String apiKey, String model) {

    public GeminiProperties {
        if (model == null || model.isBlank()) {
            model = "gemini-3.1-flash-lite";
        }
    }
}
