package de.maurice.finanzalert.domain.model;

import de.maurice.finanzalert.domain.vo.Price;

import java.time.LocalDate;

/**
 * Eine OHLCV-Kerze (Open/High/Low/Close/Volume) fuer einen Handelstag.
 */
public record Candle(
        LocalDate date,
        Price open,
        Price high,
        Price low,
        Price close,
        long volume
) {
}
