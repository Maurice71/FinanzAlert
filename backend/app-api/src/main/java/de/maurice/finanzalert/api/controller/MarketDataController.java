package de.maurice.finanzalert.api.controller;

import de.maurice.finanzalert.api.dto.CandleResponse;
import de.maurice.finanzalert.api.dto.QuoteResponse;
import de.maurice.finanzalert.application.port.out.MarketDataProvider;
import de.maurice.finanzalert.domain.vo.Symbol;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/market-data")
public class MarketDataController {

    private final MarketDataProvider marketDataProvider;

    public MarketDataController(MarketDataProvider marketDataProvider) {
        this.marketDataProvider = marketDataProvider;
    }

    @GetMapping("/{symbol}/quote")
    public QuoteResponse getQuote(@PathVariable String symbol) {
        return QuoteResponse.from(marketDataProvider.getQuote(Symbol.of(symbol)));
    }

    @GetMapping("/{symbol}/candles")
    public List<CandleResponse> getCandles(
            @PathVariable String symbol,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return marketDataProvider.getDailyCandles(Symbol.of(symbol), from, to).stream()
                .map(CandleResponse::from)
                .toList();
    }
}
