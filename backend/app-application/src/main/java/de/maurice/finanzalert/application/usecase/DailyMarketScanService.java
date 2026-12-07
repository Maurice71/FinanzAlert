package de.maurice.finanzalert.application.usecase;

import de.maurice.finanzalert.application.filter.MajorIndexFilter;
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
import de.maurice.finanzalert.domain.model.Candle;
import de.maurice.finanzalert.domain.model.Quote;
import de.maurice.finanzalert.domain.model.ScanRun;
import de.maurice.finanzalert.domain.model.Threshold;
import de.maurice.finanzalert.domain.model.TradingSignal;
import de.maurice.finanzalert.domain.vo.Percentage;
import de.maurice.finanzalert.domain.vo.Symbol;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Orchestriert den boersentaeglichen Scan: Symbol-Pool aufbauen, je Symbol
 * Schwellenwerte pruefen, bei Ueberschreitung Candles+News holen, per LLM
 * analysieren und bei actionable Signal eine Benachrichtigung versenden.
 * <p>
 * Fail-safe, nicht fail-silent: Ein einzelnes fehlerhaftes Symbol (API-Timeout,
 * Parsing-Fehler etc.) wird geloggt und uebersprungen, bricht aber NIEMALS den
 * gesamten Lauf ab. Idempotent ueber ScanRunRepository: ein bereits an diesem
 * Tag abgeschlossener Lauf wird nicht wiederholt (Scheduler-Retry-Schutz).
 */
public class DailyMarketScanService implements DailyMarketScanUseCase {

    private static final Logger log = LoggerFactory.getLogger(DailyMarketScanService.class);

    private static final long THROTTLE_MS = 8_000L;

    private final DiscoveryProvider discoveryProvider;
    private final WatchlistRepository watchlistRepository;
    private final MarketDataProvider marketDataProvider;
    private final NewsProvider newsProvider;
    private final ThresholdRepository thresholdRepository;
    private final SignalAnalyzer signalAnalyzer;
    private final NotificationSender notificationSender;
    private final ScanRunRepository scanRunRepository;
    private final TradingSignalRepository tradingSignalRepository;

    public DailyMarketScanService(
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
        this.discoveryProvider = discoveryProvider;
        this.watchlistRepository = watchlistRepository;
        this.marketDataProvider = marketDataProvider;
        this.newsProvider = newsProvider;
        this.thresholdRepository = thresholdRepository;
        this.signalAnalyzer = signalAnalyzer;
        this.notificationSender = notificationSender;
        this.scanRunRepository = scanRunRepository;
        this.tradingSignalRepository = tradingSignalRepository;
    }

    @Override
    public ScanResult execute() {
        LocalDate today = LocalDate.now();

        if (scanRunRepository.findByRunDate(today)
                .map(run -> run.status() == ScanRun.Status.COMPLETED)
                .orElse(false)) {
            log.info("Scan fuer {} bereits abgeschlossen, ueberspringe (Idempotenz-Schutz).", today);
            return new ScanResult(0, 0, 0);
        }

        Instant startedAt = Instant.now();
        Set<Symbol> symbolPool = buildSymbolPool();
        List<Threshold> activeThresholds = thresholdRepository.findAllActive();

        int signalsGenerated = 0;
        int notificationsSent = 0;

        for (Symbol symbol : symbolPool) {
            try {
                Quote quote = marketDataProvider.getQuote(symbol);
                Percentage change = quote.changeFromPreviousClose();
                boolean triggered = activeThresholds.stream().anyMatch(t -> t.isTriggeredBy(change));

                if (!triggered) {
                    throttle();
                    continue;
                }

                // Zusaetzliche Pause vor dem teureren time_series-Call, damit das
                // 8-Credits/Minute-Freikontingent von Twelve Data auch bei
                // getQuote()+getDailyCandles() im selben Durchlauf nicht reisst.
                throttle();
                List<Candle> candles = marketDataProvider.getDailyCandles(symbol, today.minusDays(30), today);
                List<NewsProvider.NewsItem> news = newsProvider.getNews(symbol, today.minusDays(3), today);

                TradingSignal signal = signalAnalyzer.analyze(quote, candles, news);
                TradingSignal persisted = tradingSignalRepository.save(signal);
                signalsGenerated++;

                if (persisted.isActionable()) {
                    notificationSender.send(persisted, quote);
                    notificationsSent++;
                }
            } catch (Exception e) {
                log.warn("Scan fuer Symbol {} fehlgeschlagen, ueberspringe: {}", symbol, e.getMessage());
            }
            throttle();
        }

        scanRunRepository.save(new ScanRun(
                null, today, ScanRun.Status.COMPLETED,
                startedAt, Instant.now(), symbolPool.size(), signalsGenerated
        ));

        return new ScanResult(symbolPool.size(), signalsGenerated, notificationsSent);
    }

    /**
     * Baut den Symbol-Pool aus zwei Quellen:
     * 1. Alle aktiven Watchlist-Items (manuell gepflegt, kein Filter - Nutzer
     *    traegt hier selbst die Verantwortung fuer Trade-Republic-Handelbarkeit).
     * 2. Discovery-Kandidaten von Alpha Vantage, gefiltert auf S&amp;P-500/NASDAQ-100-
     *    Mitgliedschaft als Naeherung fuer Trade-Republic-Handelbarkeit (MajorIndexFilter).
     *    Dies ist der ALLEINIGE Discovery-Filter; die fruehere regex-basierte
     *    SPAC-Warrant-Heuristik wurde vollstaendig ersetzt.
     */
    private Set<Symbol> buildSymbolPool() {
        Set<Symbol> pool = new LinkedHashSet<>();
        watchlistRepository.findAllActive().forEach(item -> pool.add(item.symbol()));
        discoveryProvider.findTodaysCandidates().stream()
                .filter(MajorIndexFilter::isInMajorIndex)
                .forEach(pool::add);
        return pool;
    }

    private void throttle() {
        try {
            Thread.sleep(THROTTLE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
