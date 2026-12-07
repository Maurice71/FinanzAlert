package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.model.Candle;
import de.maurice.finanzalert.domain.model.Quote;
import de.maurice.finanzalert.domain.model.TradingSignal;

import java.util.List;

/**
 * Port fuer die LLM-gestuetzte Analyse. Implementiert durch Gemini (ADR-0003).
 * Der Adapter MUSS fail-safe sein: bei jedem Fehler wird ein neutrales HOLD-Signal
 * mit der Fehlermeldung als reasoning zurueckgegeben, niemals eine Exception propagiert.
 */
public interface SignalAnalyzer {

    TradingSignal analyze(Quote quote, List<Candle> candles, List<NewsProvider.NewsItem> news);
}
