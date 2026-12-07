package de.maurice.finanzalert.domain.model;

import de.maurice.finanzalert.domain.vo.Percentage;

/**
 * Konfigurierbare Schwellenwert-Regel: ab welcher absoluten Kursveraenderung
 * ein Symbol fuer eine tiefere Analyse (Candles + News + LLM) qualifiziert wird.
 */
public record Threshold(
        Long id,
        String name,
        Percentage minAbsoluteChange,
        boolean active
) {

    public boolean isTriggeredBy(Percentage observedChange) {
        return active && observedChange.exceedsAbsolute(minAbsoluteChange);
    }
}
