package de.maurice.finanzalert.api.config;

import de.maurice.finanzalert.application.port.in.DailyMarketScanUseCase;
import de.maurice.finanzalert.application.port.out.DiscoveryProvider;
import de.maurice.finanzalert.application.port.out.MarketDataProvider;
import de.maurice.finanzalert.application.port.out.NewsProvider;
import de.maurice.finanzalert.application.port.out.NotificationSender;
import de.maurice.finanzalert.application.port.out.ScanRunRepository;
import de.maurice.finanzalert.application.port.out.SignalAnalyzer;
import de.maurice.finanzalert.application.port.out.ThresholdRepository;
import de.maurice.finanzalert.application.port.out.TradingSignalRepository;
import de.maurice.finanzalert.application.port.out.WatchlistRepository;
import de.maurice.finanzalert.application.usecase.DailyMarketScanService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Verdrahtet den Use-Case-Service manuell, da DailyMarketScanService bewusst
 * keine Spring-Annotationen traegt (app-application bleibt framework-frei,
 * siehe ADR-0005 - Hexagonale Architektur).
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public DailyMarketScanUseCase dailyMarketScanUseCase(
            DiscoveryProvider discoveryProvider,
            WatchlistRepository watchlistRepository,
            MarketDataProvider marketDataProvider,
            NewsProvider newsProvider,
            ThresholdRepository thresholdRepository,
            SignalAnalyzer signalAnalyzer,
            NotificationSender notificationSender,
            ScanRunRepository scanRunRepository,
            TradingSignalRepository tradingSignalRepository
    ) {
        return new DailyMarketScanService(
                discoveryProvider,
                watchlistRepository,
                marketDataProvider,
                newsProvider,
                thresholdRepository,
                signalAnalyzer,
                notificationSender,
                scanRunRepository,
                tradingSignalRepository
        );
    }
}
