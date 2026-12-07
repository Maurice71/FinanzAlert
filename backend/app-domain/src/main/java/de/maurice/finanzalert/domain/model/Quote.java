package de.maurice.finanzalert.domain.model;

import de.maurice.finanzalert.domain.vo.Percentage;
import de.maurice.finanzalert.domain.vo.Price;
import de.maurice.finanzalert.domain.vo.Symbol;

import java.time.Instant;

/**
 * Momentaufnahme eines Kurses zu einem Zeitpunkt (Realtime/Delayed Quote).
 */
public record Quote(
        Symbol symbol,
        Price current,
        Price previousClose,
        Price dayHigh,
        Price dayLow,
        Instant fetchedAt
) {

    public Percentage changeFromPreviousClose() {
        return Percentage.between(previousClose.value(), current.value());
    }
}
