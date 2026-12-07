package de.maurice.finanzalert.infrastructure.config;

import de.maurice.finanzalert.infrastructure.analysis.gemini.GeminiProperties;
import de.maurice.finanzalert.infrastructure.discovery.alphavantage.AlphaVantageProperties;
import de.maurice.finanzalert.infrastructure.marketdata.twelvedata.TwelveDataProperties;
import de.maurice.finanzalert.infrastructure.news.marketaux.MarketauxProperties;
import de.maurice.finanzalert.infrastructure.notification.telegram.TelegramProperties;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Zentraler RestClient-Bean fuer alle externen API-Aufrufe. Nutzt Apache
 * HttpClient5 als Transport (statt Javas Default-HttpClient) und setzt einen
 * realistischen Browser-Header-Satz, um False-Positives bei Bot-Erkennung
 * mancher Provider zu vermeiden (siehe ADR-0002 Nachtrag: Finnhub-Migration).
 */
@Configuration
@EnableConfigurationProperties({
        TwelveDataProperties.class,
        TelegramProperties.class,
        AlphaVantageProperties.class,
        MarketauxProperties.class,
        GeminiProperties.class
})
public class RestClientConfig {

    @Bean
    public RestClient restClient() {
        var httpClient = HttpClients.createDefault();
        var requestFactory = new HttpComponentsClientHttpRequestFactory(httpClient);

        return RestClient.builder()
                .requestFactory(requestFactory)
                .defaultHeader("User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                                + "(KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
                .defaultHeader("Accept", "application/json, text/plain, */*")
                .defaultHeader("Accept-Language", "de-DE,de;q=0.9,en-US;q=0.8,en;q=0.7")
                .defaultHeader("Connection", "keep-alive")
                .defaultHeader("Sec-Fetch-Dest", "empty")
                .defaultHeader("Sec-Fetch-Mode", "cors")
                .defaultHeader("Sec-Fetch-Site", "cross-site")
                .build();
    }
}
