package de.maurice.finanzalert.domain.vo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SymbolTest {

    @Test
    void normalisiertAufGrossbuchstabenOhneLeerzeichen() {
        assertEquals("AAPL", Symbol.of("  aapl ").value());
    }

    @Test
    void gleicheSymboleSindGleich() {
        assertEquals(Symbol.of("msft"), Symbol.of("MSFT"));
    }

    @Test
    void lehntLeereSymboleAb() {
        assertThrows(IllegalArgumentException.class, () -> Symbol.of(null));
        assertThrows(IllegalArgumentException.class, () -> Symbol.of("   "));
    }
}
