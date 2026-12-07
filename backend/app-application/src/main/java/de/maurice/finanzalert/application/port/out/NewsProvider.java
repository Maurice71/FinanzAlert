package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.vo.Symbol;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Port fuer symbolbezogene Finanznachrichten inkl. Sentiment-Score. Implementiert durch Marketaux.
 */
public interface NewsProvider {

    List<NewsItem> getNews(Symbol symbol, LocalDate from, LocalDate to);

    record NewsItem(String headline, String summary, double sentimentScore, Instant publishedAt) {
    }
}
