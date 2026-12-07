package de.maurice.finanzalert.infrastructure.discovery.alphavantage;

import de.maurice.finanzalert.application.port.out.DiscoveryProvider;
import de.maurice.finanzalert.domain.vo.Symbol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Fail-safe: Bei jedem Fehler (Rate-Limit, Timeout, Parsing) wird eine leere
 * Liste zurueckgegeben statt einer Exception, damit der Scan trotzdem mit der
 * Watchlist alleine weiterlaufen kann.
 */
@Component
public class AlphaVantageDiscoveryClient implements DiscoveryProvider {

    private static final Logger log = LoggerFactory.getLogger(AlphaVantageDiscoveryClient.class);

    private final RestClient restClient;
    private final AlphaVantageProperties properties;

    public AlphaVantageDiscoveryClient(RestClient restClient, AlphaVantageProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public List<Symbol> findTodaysCandidates() {
        try {
            TopGainersLosersResponse response = restClient.get()
                    .uri(properties.baseUrl() + "/query?function=TOP_GAINERS_LOSERS&apikey={apikey}",
                            properties.apiKey())
                    .retrieve()
                    .body(TopGainersLosersResponse.class);

            if (response == null) {
                return List.of();
            }

            Set<Symbol> combined = new LinkedHashSet<>();
            addAll(combined, response.topGainers());
            addAll(combined, response.topLosers());
            addAll(combined, response.mostActivelyTraded());

            return List.copyOf(combined);
        } catch (Exception e) {
            log.warn("Alpha Vantage Discovery fehlgeschlagen, liefere leere Kandidatenliste: {}", e.getMessage());
            return List.of();
        }
    }

    private void addAll(Set<Symbol> target, List<TopGainersLosersResponse.TickerEntry> entries) {
        if (entries == null) {
            return;
        }
        entries.stream()
                .map(TopGainersLosersResponse.TickerEntry::ticker)
                .filter(ticker -> ticker != null && !ticker.isBlank())
                .map(Symbol::of)
                .forEach(target::add);
    }
}
