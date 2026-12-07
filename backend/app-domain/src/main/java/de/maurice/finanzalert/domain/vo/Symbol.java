package de.maurice.finanzalert.domain.vo;

/**
 * Value Object fuer ein Ticker-Symbol (z. B. "AAPL").
 * Normalisiert immer auf Grossbuchstaben ohne fuehrende/folgende Leerzeichen.
 */
public record Symbol(String value) {

    public Symbol {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Symbol darf nicht leer sein");
        }
        value = value.trim().toUpperCase();
    }

    public static Symbol of(String raw) {
        return new Symbol(raw);
    }

    @Override
    public String toString() {
        return value;
    }
}
