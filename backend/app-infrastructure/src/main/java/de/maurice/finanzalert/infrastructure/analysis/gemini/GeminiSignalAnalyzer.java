package de.maurice.finanzalert.infrastructure.analysis.gemini;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.maurice.finanzalert.application.port.out.NewsProvider;
import de.maurice.finanzalert.application.port.out.SignalAnalyzer;
import de.maurice.finanzalert.domain.model.Candle;
import de.maurice.finanzalert.domain.model.Quote;
import de.maurice.finanzalert.domain.model.TradingSignal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * LLM-gestuetzte Signal-Analyse via rohem REST-Call gegen die Gemini API
 * (bewusst ohne Spring AI, um volle Kontrolle ueber responseMimeType/Schema
 * zu behalten). "Grounding": dem Modell werden AUSSCHLIESSLICH konkret
 * abgerufene Datenpunkte (Quote, Candles, News) injiziert; es wird explizit
 * angewiesen, kein externes/gespeichertes Marktwissen zu verwenden, um
 * Halluzination zu reduzieren.
 * <p>
 * Fail-safe (siehe CLAUDE.md Guardrail #5): jeder Fehler fuehrt zu einem
 * neutralen HOLD-Signal mit der Fehlermeldung als reasoning, NIEMALS zu einer
 * propagierten Exception.
 */
@Component
public class GeminiSignalAnalyzer implements SignalAnalyzer {

    private static final Logger log = LoggerFactory.getLogger(GeminiSignalAnalyzer.class);
    /**
     * Der API-Key wird bewusst NICHT als Query-Parameter uebergeben, sondern im
     * Header "x-goog-api-key". So landet er weder in Exception-Messages (die
     * geloggt und als reasoning persistiert werden) noch in Access-Logs.
     */
    private static final String ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent";
    private static final String API_KEY_HEADER = "x-goog-api-key";

    private final RestClient restClient;
    private final GeminiProperties properties;
    private final ObjectMapper objectMapper;

    public GeminiSignalAnalyzer(RestClient restClient, GeminiProperties properties, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    public TradingSignal analyze(Quote quote, List<Candle> candles, List<NewsProvider.NewsItem> news) {
        try {
            String prompt = buildPrompt(quote, candles, news);

            GeminiResponse response = restClient.post()
                    .uri(ENDPOINT_TEMPLATE, properties.model())
                    .header(API_KEY_HEADER, properties.apiKey())
                    .body(GeminiRequest.of(prompt))
                    .retrieve()
                    .body(GeminiResponse.class);

            if (response == null) {
                throw new IllegalStateException("Gemini-Antwort war leer");
            }

            GeminiSignalPayload payload = objectMapper.readValue(response.extractJsonText(), GeminiSignalPayload.class);

            return new TradingSignal(
                    null,
                    quote.symbol(),
                    TradingSignal.SignalType.valueOf(payload.signal().toUpperCase()),
                    payload.confidence(),
                    payload.reasoning(),
                    payload.riskFlags(),
                    Instant.now()
            );
        } catch (Exception e) {
            log.warn("Gemini-Analyse fuer {} fehlgeschlagen, falle auf neutrales HOLD-Signal zurueck: {}",
                    quote.symbol(), e.getMessage());
            return new TradingSignal(
                    null,
                    quote.symbol(),
                    TradingSignal.SignalType.HOLD,
                    0.0,
                    "Analyse konnte nicht durchgefuehrt werden: " + e.getMessage(),
                    List.of("ANALYSE_FEHLGESCHLAGEN"),
                    Instant.now()
            );
        }
    }

    private String buildPrompt(Quote quote, List<Candle> candles, List<NewsProvider.NewsItem> news) {
        String candleLines = candles.stream()
                .map(c -> "%s: O=%s H=%s L=%s C=%s Vol=%d".formatted(
                        c.date(), c.open(), c.high(), c.low(), c.close(), c.volume()))
                .collect(Collectors.joining("\n"));

        String newsLines = news.isEmpty()
                ? "Keine aktuellen Nachrichten verfuegbar."
                : news.stream()
                .map(n -> "- \"%s\" (Sentiment: %.2f)".formatted(n.headline(), n.sentimentScore()))
                .collect(Collectors.joining("\n"));

        return """
                Du bist ein quantitativer Marktanalyst. Analysiere AUSSCHLIESSLICH die unten
                aufgefuehrten, konkret abgerufenen Daten. Verwende KEIN externes oder aus
                deinem Training gespeichertes Wissen ueber dieses Unternehmen oder den Markt.

                Symbol: %s
                Aktueller Kurs: %s
                Vortagesschluss: %s
                Tageshoch: %s
                Tagestief: %s

                Kursverlauf (letzte Handelstage, OHLCV):
                %s

                Aktuelle Nachrichtenlage:
                %s

                Gib eine Einschaetzung im folgenden JSON-Format zurueck (NUR das JSON, keinen
                weiteren Text):
                {
                  "signal": "BUY" | "SELL" | "HOLD",
                  "confidence": <Zahl zwischen 0.0 und 1.0>,
                  "reasoning": "<deskriptive, analytische Begruendung auf Deutsch, z.B.
                                 'RSI im ueberkauften Bereich, Kurs 5%% ueber 20-Tage-Durchschnitt'.
                                 KEINE imperativen Handlungsaufforderungen wie 'Jetzt verkaufen'.
                                 Dies ist eine generische Information, keine personalisierte
                                 Anlageberatung.>",
                  "riskFlags": ["<Liste erkannter Risikofaktoren, z.B. 'HOHE_VOLATILITAET'>"]
                }
                """.formatted(
                quote.symbol(), quote.current(), quote.previousClose(), quote.dayHigh(), quote.dayLow(),
                candleLines, newsLines
        );
    }
}
