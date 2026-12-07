package de.maurice.finanzalert.domain.vo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PriceTest {

    @Test
    void speichertMitVierNachkommastellen() {
        assertEquals(new BigDecimal("187.4200"), Price.of(187.42).value());
    }

    @Test
    void lehntNegativeKurseAb() {
        assertThrows(IllegalArgumentException.class, () -> Price.of(-0.01));
    }

    @Test
    void erlaubtNull() {
        assertEquals(new BigDecimal("0.0000"), new Price(BigDecimal.ZERO).value());
    }

    @Test
    void lehntFehlendenWertAb() {
        assertThrows(IllegalArgumentException.class, () -> new Price(null));
    }
}
