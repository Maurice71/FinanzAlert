package de.maurice.finanzalert.infrastructure.news.marketaux;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "marketaux")
public record MarketauxProperties(String apiKey, String baseUrl) {

    public MarketauxProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://api.marketaux.com/v1";
        }
    }
}
