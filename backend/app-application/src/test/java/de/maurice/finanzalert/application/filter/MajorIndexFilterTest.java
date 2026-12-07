package de.maurice.finanzalert.application.filter;

import de.maurice.finanzalert.domain.vo.Symbol;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MajorIndexFilterTest {

    @Test
    void erkenntSp500Mitglied() {
        assertTrue(MajorIndexFilter.isInMajorIndex(Symbol.of("AAPL")));
    }

    @Test
    void erkenntNasdaq100OnlyMitglied() {
        assertTrue(MajorIndexFilter.isInMajorIndex(Symbol.of("ASML")));
    }

    @Test
    void lehntUnbekanntesSymbolAb() {
        assertFalse(MajorIndexFilter.isInMajorIndex(Symbol.of("NICHTEXISTENTXYZ")));
    }
}
