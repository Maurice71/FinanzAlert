package de.maurice.finanzalert.infrastructure.marketdata.twelvedata;

import de.maurice.finanzalert.application.port.out.MarketDataProvider;
import de.maurice.finanzalert.domain.model.Candle;
import de.maurice.finanzalert.domain.model.Quote;
import de.maurice.finanzalert.domain.vo.Price;
import de.maurice.finanzalert.domain.vo.Symbol;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class TwelveDataClient implements MarketDataProvider {

    private final RestClient restClient;
    private final TwelveDataProperties properties;

    public TwelveDataClient(RestClient restClient, TwelveDataProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public Quote getQuote(Symbol symbol) {
        TwelveDataQuoteResponse response = restClient.get()
                .uri(properties.baseUrl() + "/quote?symbol={symbol}&apikey={apikey}",
                        symbol.value(), properties.apiKey())
                .retrieve()
                .body(TwelveDataQuoteResponse.class);

        if (response == null || response.close() == null) {
            throw new MarketDataUnavailableException("Twelve Data lieferte keine Quote-Daten fuer " + symbol);
        }

        return new Quote(
                symbol,
                Price.of(Double.parseDouble(response.close())),
                Price.of(Double.parseDouble(response.previous_close())),
                Price.of(Double.parseDouble(response.high())),
                Price.of(Double.parseDouble(response.low())),
                Instant.now()
        );
    }

    @Override
    public List<Candle> getDailyCandles(Symbol symbol, LocalDate from, LocalDate to) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        TwelveDataTimeSeriesResponse response = restClient.get()
                .uri(properties.baseUrl()
                                + "/time_series?symbol={symbol}&interval=1day&start_date={from}&end_date={to}&apikey={apikey}",
                        symbol.value(), from.format(fmt), to.format(fmt), properties.apiKey())
                .retrieve()
                .body(TwelveDataTimeSeriesResponse.class);

        if (response == null || response.values() == null || response.values().isEmpty()) {
            throw new MarketDataUnavailableException("Twelve Data lieferte keine Candle-Daten fuer " + symbol);
        }

        List<Candle> candles = new ArrayList<>();
        for (TwelveDataTimeSeriesResponse.Value value : response.values()) {
            candles.add(new Candle(
                    LocalDate.parse(value.datetime().substring(0, 10)),
                    Price.of(Double.parseDouble(value.open())),
                    Price.of(Double.parseDouble(value.high())),
                    Price.of(Double.parseDouble(value.low())),
                    Price.of(Double.parseDouble(value.close())),
                    value.volume() != null ? Long.parseLong(value.volume()) : 0L
            ));
        }
        return candles;
    }

    public static class MarketDataUnavailableException extends RuntimeException {
        public MarketDataUnavailableException(String message) {
            super(message);
        }
    }
}
