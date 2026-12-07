package de.maurice.finanzalert.domain.model;

import de.maurice.finanzalert.domain.vo.Symbol;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TradingSignalTest {

    private TradingSignal signal(TradingSignal.SignalType type, double confidence, List<String> riskFlags) {
        return new TradingSignal(null, Symbol.of("AAPL"), type, confidence, "Testbegruendung", riskFlags, Instant.now());
    }

    @Test
    void buyUndSellSindActionableHoldNicht() {
        assertTrue(signal(TradingSignal.SignalType.BUY, 0.8, List.of()).isActionable());
        assertTrue(signal(TradingSignal.SignalType.SELL, 0.8, List.of()).isActionable());
        assertFalse(signal(TradingSignal.SignalType.HOLD, 0.8, List.of()).isActionable());
    }

    @Test
    void lehntConfidenceAusserhalbVonNullBisEinsAb() {
        assertThrows(IllegalArgumentException.class, () -> signal(TradingSignal.SignalType.BUY, 1.01, List.of()));
        assertThrows(IllegalArgumentException.class, () -> signal(TradingSignal.SignalType.BUY, -0.01, List.of()));
    }

    @Test
    void akzeptiertGrenzwerte() {
        assertDoesNotThrow(() -> signal(TradingSignal.SignalType.HOLD, 0.0, List.of()));
        assertDoesNotThrow(() -> signal(TradingSignal.SignalType.BUY, 1.0, List.of()));
    }

    @Test
    void riskFlagsSindNieNullUndUnveraenderlich() {
        TradingSignal ohneFlags = signal(TradingSignal.SignalType.HOLD, 0.5, null);
        assertTrue(ohneFlags.riskFlags().isEmpty());

        List<String> flags = new ArrayList<>(List.of("HOHE_VOLATILITAET"));
        TradingSignal mitFlags = signal(TradingSignal.SignalType.SELL, 0.7, flags);
        flags.add("NACHTRAEGLICH");

        assertEquals(List.of("HOHE_VOLATILITAET"), mitFlags.riskFlags(), "Defensive Kopie");
        assertThrows(UnsupportedOperationException.class, () -> mitFlags.riskFlags().add("X"));
    }
}
