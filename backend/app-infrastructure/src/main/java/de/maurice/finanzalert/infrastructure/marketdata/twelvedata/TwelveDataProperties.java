package de.maurice.finanzalert.infrastructure.marketdata.twelvedata;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "twelvedata")
public record TwelveDataProperties(String apiKey, String baseUrl) {

    public TwelveDataProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://api.twelvedata.com";
        }
    }
}
