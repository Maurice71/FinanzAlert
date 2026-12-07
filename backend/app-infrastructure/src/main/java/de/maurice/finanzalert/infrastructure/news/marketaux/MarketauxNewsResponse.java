package de.maurice.finanzalert.infrastructure.news.marketaux;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MarketauxNewsResponse(List<Article> data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Article(
            String title,
            String description,
            String published_at,
            List<Entity> entities
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Entity(String symbol, Double sentiment_score) {
    }
}
