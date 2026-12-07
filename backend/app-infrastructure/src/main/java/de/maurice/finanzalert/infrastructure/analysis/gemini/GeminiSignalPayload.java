package de.maurice.finanzalert.infrastructure.analysis.gemini;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Erwartetes JSON-Schema der LLM-Antwort. Wird dem Modell explizit im Prompt vorgegeben.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GeminiSignalPayload(
        String signal,
        double confidence,
        String reasoning,
        List<String> riskFlags
) {
}
