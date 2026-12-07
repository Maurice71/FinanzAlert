package de.maurice.finanzalert.domain.model;

import de.maurice.finanzalert.domain.vo.Percentage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThresholdTest {

    @Test
    void aktiveSchwelleWirdDurchGrosseBewegungAusgeloest() {
        Threshold threshold = new Threshold(1L, "Standard", Percentage.of(3.0), true);

        assertTrue(threshold.isTriggeredBy(Percentage.of(4.2)));
        assertTrue(threshold.isTriggeredBy(Percentage.of(-3.1)), "Kursverluste zaehlen ebenfalls");
        assertFalse(threshold.isTriggeredBy(Percentage.of(1.5)));
    }

    @Test
    void inaktiveSchwelleLoestNieAus() {
        Threshold threshold = new Threshold(1L, "Deaktiviert", Percentage.of(3.0), false);

        assertFalse(threshold.isTriggeredBy(Percentage.of(10.0)));
    }
}
