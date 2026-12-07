package de.maurice.finanzalert.api.dto;

import de.maurice.finanzalert.domain.model.Candle;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CandleResponse(
        LocalDate date,
        BigDecimal open,
        BigDecimal high,
        BigDecimal low,
        BigDecimal close,
        long volume
) {
    public static CandleResponse from(Candle candle) {
        return new CandleResponse(
                candle.date(),
                candle.open().value(),
                candle.high().value(),
                candle.low().value(),
                candle.close().value(),
                candle.volume()
        );
    }
}
