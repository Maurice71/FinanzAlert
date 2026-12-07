package de.maurice.finanzalert.domain.vo;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Value Object fuer eine prozentuale Veraenderung (z. B. +3.42%).
 * Intern als Prozent-Zahl gespeichert, NICHT als Bruch (3.42 statt 0.0342).
 */
public record Percentage(BigDecimal value) {

    public Percentage {
        if (value == null) {
            throw new IllegalArgumentException("Percentage-Value darf nicht null sein");
        }
        value = value.setScale(4, RoundingMode.HALF_UP);
    }

    public static Percentage of(double value) {
        return new Percentage(BigDecimal.valueOf(value));
    }

    /**
     * Berechnet die prozentuale Veraenderung von 'from' zu 'to'.
     */
    public static Percentage between(BigDecimal from, BigDecimal to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("from/to duerfen nicht null sein");
        }
        if (from.compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Division durch Null: Basiswert 'from' ist 0");
        }
        BigDecimal diff = to.subtract(from);
        BigDecimal ratio = diff.divide(from, MathContext.DECIMAL64);
        return new Percentage(ratio.multiply(BigDecimal.valueOf(100)));
    }

    public boolean exceedsAbsolute(Percentage threshold) {
        return value.abs().compareTo(threshold.value.abs()) >= 0;
    }

    public boolean isPositive() {
        return value.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public String toString() {
        return value.toPlainString() + "%";
    }
}
