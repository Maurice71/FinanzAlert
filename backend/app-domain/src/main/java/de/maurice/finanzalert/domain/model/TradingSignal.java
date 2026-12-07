package de.maurice.finanzalert.domain.model;

import de.maurice.finanzalert.domain.vo.Symbol;

import java.time.Instant;
import java.util.List;

/**
 * Das Ergebnis der LLM-Analyse: eine BUY/SELL/HOLD-Einschaetzung mit Begruendung.
 *
 * WICHTIG (siehe ADR-0001): reasoning muss deskriptiv/analytisch formuliert sein
 * ("RSI ueberkauft, Kurs 5% ueber 20-Tage-Durchschnitt"), NIEMALS imperativ
 * ("Jetzt verkaufen!"). Das System liefert generische Informationen, keine
 * personalisierte Anlageberatung im Sinne des WpHG/MiFID II.
 */
public record TradingSignal(
        Long id,
        Symbol symbol,
        SignalType type,
        double confidence,
        String reasoning,
        List<String> riskFlags,
        Instant generatedAt
) {

    public TradingSignal {
        if (confidence < 0.0 || confidence > 1.0) {
            throw new IllegalArgumentException("confidence muss zwischen 0.0 und 1.0 liegen: " + confidence);
        }
        riskFlags = riskFlags == null ? List.of() : List.copyOf(riskFlags);
    }

    public boolean isActionable() {
        return type == SignalType.BUY || type == SignalType.SELL;
    }

    public enum SignalType {
        BUY, SELL, HOLD
    }
}
