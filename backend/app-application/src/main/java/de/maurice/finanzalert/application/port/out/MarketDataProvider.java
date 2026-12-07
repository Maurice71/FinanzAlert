package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.model.Candle;
import de.maurice.finanzalert.domain.model.Quote;
import de.maurice.finanzalert.domain.vo.Symbol;

import java.time.LocalDate;
import java.util.List;

/**
 * Port fuer Echtzeit-/Tageskursdaten. Genau ein Adapter implementiert diesen Port
 * (aktuell Twelve Data, siehe ADR-0002 Nachtrag zur Finnhub-Migration).
 */
public interface MarketDataProvider {

    Quote getQuote(Symbol symbol);

    List<Candle> getDailyCandles(Symbol symbol, LocalDate from, LocalDate to);
}
