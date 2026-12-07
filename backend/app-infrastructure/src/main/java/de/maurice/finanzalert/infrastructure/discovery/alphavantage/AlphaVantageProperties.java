package de.maurice.finanzalert.infrastructure.discovery.alphavantage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "alphavantage")
public record AlphaVantageProperties(String apiKey, String baseUrl) {

    public AlphaVantageProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://www.alphavantage.co";
        }
    }
}
