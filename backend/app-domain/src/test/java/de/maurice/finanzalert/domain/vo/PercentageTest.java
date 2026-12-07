package de.maurice.finanzalert.domain.vo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PercentageTest {

    @Test
    void berechnetProzentualeVeraenderungZwischenZweiWerten() {
        Percentage change = Percentage.between(new BigDecimal("100"), new BigDecimal("103.42"));

        assertEquals(new BigDecimal("3.4200"), change.value());
        assertTrue(change.isPositive());
    }

    @Test
    void berechnetNegativeVeraenderung() {
        Percentage change = Percentage.between(new BigDecimal("200"), new BigDecimal("190"));

        assertEquals(new BigDecimal("-5.0000"), change.value());
        assertFalse(change.isPositive());
    }

    @Test
    void wirftBeiBasiswertNull() {
        assertThrows(ArithmeticException.class,
                () -> Percentage.between(BigDecimal.ZERO, BigDecimal.TEN));
    }

    @Test
    void lehntNullWerteAb() {
        assertThrows(IllegalArgumentException.class, () -> new Percentage(null));
        assertThrows(IllegalArgumentException.class, () -> Percentage.between(null, BigDecimal.ONE));
    }

    @Test
    void vergleichtAbsolutwerteGegenSchwellenwert() {
        Percentage threshold = Percentage.of(3.0);

        assertTrue(Percentage.of(-3.5).exceedsAbsolute(threshold), "Kursverlust ueber Schwelle zaehlt");
        assertTrue(Percentage.of(3.0).exceedsAbsolute(threshold), "Genau auf der Schwelle zaehlt");
        assertFalse(Percentage.of(2.99).exceedsAbsolute(threshold));
    }

    @Test
    void rundetAufVierNachkommastellen() {
        assertEquals(new BigDecimal("1.2346"), Percentage.of(1.23456).value());
        assertEquals("1.2346%", Percentage.of(1.23456).toString());
    }
}
