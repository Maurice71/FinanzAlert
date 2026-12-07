package de.maurice.finanzalert.infrastructure.news.marketaux;

import de.maurice.finanzalert.application.port.out.NewsProvider;
import de.maurice.finanzalert.domain.vo.Symbol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class MarketauxNewsClient implements NewsProvider {

    private static final Logger log = LoggerFactory.getLogger(MarketauxNewsClient.class);

    private final RestClient restClient;
    private final MarketauxProperties properties;

    public MarketauxNewsClient(RestClient restClient, MarketauxProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public List<NewsItem> getNews(Symbol symbol, LocalDate from, LocalDate to) {
        try {
            DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
            MarketauxNewsResponse response = restClient.get()
                    .uri(properties.baseUrl()
                                    + "/news/all?symbols={symbol}&published_after={from}&published_before={to}&language=de,en&api_token={apikey}",
                            symbol.value(), from.format(fmt), to.format(fmt), properties.apiKey())
                    .retrieve()
                    .body(MarketauxNewsResponse.class);

            if (response == null || response.data() == null) {
                return List.of();
            }

            List<NewsItem> items = new ArrayList<>();
            for (MarketauxNewsResponse.Article article : response.data()) {
                double sentiment = findSentimentForSymbol(article, symbol);
                items.add(new NewsItem(
                        article.title(),
                        article.description(),
                        sentiment,
                        article.published_at() != null ? Instant.parse(article.published_at()) : Instant.now()
                ));
            }
            return items;
        } catch (Exception e) {
            log.warn("Marketaux News-Abruf fuer {} fehlgeschlagen, liefere leere Liste: {}", symbol, e.getMessage());
            return List.of();
        }
    }

    private double findSentimentForSymbol(MarketauxNewsResponse.Article article, Symbol symbol) {
        if (article.entities() == null) {
            return 0.0;
        }
        return article.entities().stream()
                .filter(e -> symbol.value().equalsIgnoreCase(e.symbol()))
                .map(MarketauxNewsResponse.Entity::sentiment_score)
                .filter(s -> s != null)
                .findFirst()
                .orElse(0.0);
    }
}
