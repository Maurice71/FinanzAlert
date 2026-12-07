package de.maurice.finanzalert.api.dto;

import de.maurice.finanzalert.domain.model.TradingSignal;

import java.time.Instant;
import java.util.List;

public record TradingSignalResponse(
        Long id,
        String symbol,
        String type,
        double confidence,
        String reasoning,
        List<String> riskFlags,
        Instant generatedAt
) {
    public static TradingSignalResponse from(TradingSignal signal) {
        return new TradingSignalResponse(
                signal.id(),
                signal.symbol().value(),
                signal.type().name(),
                signal.confidence(),
                signal.reasoning(),
                signal.riskFlags(),
                signal.generatedAt()
        );
    }
}
