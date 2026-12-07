package de.maurice.finanzalert.domain.vo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Value Object fuer einen Geldbetrag/Kurs. Nicht-negativ, 4 Nachkommastellen.
 */
public record Price(BigDecimal value) {

    public Price {
        if (value == null) {
            throw new IllegalArgumentException("Price-Value darf nicht null sein");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price darf nicht negativ sein: " + value);
        }
        value = value.setScale(4, RoundingMode.HALF_UP);
    }

    public static Price of(double value) {
        return new Price(BigDecimal.valueOf(value));
    }

    @Override
    public String toString() {
        return value.toPlainString();
    }
}
