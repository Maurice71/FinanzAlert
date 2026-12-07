package de.maurice.finanzalert.api.dto;

import de.maurice.finanzalert.domain.model.Quote;

import java.math.BigDecimal;
import java.time.Instant;

public record QuoteResponse(
        String symbol,
        BigDecimal current,
        BigDecimal previousClose,
        BigDecimal dayHigh,
        BigDecimal dayLow,
        BigDecimal changePercent,
        Instant fetchedAt
) {
    public static QuoteResponse from(Quote quote) {
        return new QuoteResponse(
                quote.symbol().value(),
                quote.current().value(),
                quote.previousClose().value(),
                quote.dayHigh().value(),
                quote.dayLow().value(),
                quote.changeFromPreviousClose().value(),
                quote.fetchedAt()
        );
    }
}
