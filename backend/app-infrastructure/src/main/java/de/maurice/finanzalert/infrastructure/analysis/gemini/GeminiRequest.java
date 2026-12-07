package de.maurice.finanzalert.infrastructure.analysis.gemini;

import java.util.List;
import java.util.Map;

public record GeminiRequest(List<Content> contents, Map<String, Object> generationConfig) {

    public record Content(List<Part> parts) {
    }

    public record Part(String text) {
    }

    /**
     * Erzwingt via responseMimeType=application/json valides JSON passend zum
     * GeminiSignalPayload-Schema. temperature niedrig gehalten (0.2), um
     * konsistente, wenig halluzinierte Analysen zu erhalten.
     */
    public static GeminiRequest of(String prompt) {
        return new GeminiRequest(
                List.of(new Content(List.of(new Part(prompt)))),
                Map.of(
                        "responseMimeType", "application/json",
                        "temperature", 0.2
                )
        );
    }
}
