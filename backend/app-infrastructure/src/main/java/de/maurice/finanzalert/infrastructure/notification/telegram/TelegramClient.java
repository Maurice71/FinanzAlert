package de.maurice.finanzalert.infrastructure.notification.telegram;

import de.maurice.finanzalert.application.port.out.NotificationSender;
import de.maurice.finanzalert.application.port.out.WatchlistRepository;
import de.maurice.finanzalert.domain.model.NotificationEvent;
import de.maurice.finanzalert.domain.model.Quote;
import de.maurice.finanzalert.domain.model.TradingSignal;
import de.maurice.finanzalert.domain.model.WatchlistItem;
import de.maurice.finanzalert.domain.vo.Percentage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

/**
 * Versendet Handelssignale als MarkdownV2-formatierte Telegram-Nachricht.
 * Reichert die Nachricht bei Watchlist-Symbolen um ISIN/WKN an (manuell
 * gepflegt, siehe WatchlistItem). Enthaelt immer den vollen, deutsch
 * formatierten Zeitstempel und den rechtlichen Disclaimer (ADR-0001).
 */
@Component
public class TelegramClient implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(TelegramClient.class);

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm 'Uhr'").withZone(ZoneId.of("Europe/Berlin"));

    private final RestClient restClient;
    private final TelegramProperties properties;
    private final WatchlistRepository watchlistRepository;

    public TelegramClient(RestClient restClient, TelegramProperties properties,
                           WatchlistRepository watchlistRepository) {
        this.restClient = restClient;
        this.properties = properties;
        this.watchlistRepository = watchlistRepository;
    }

    @Override
    public NotificationEvent send(TradingSignal signal, Quote quote) {
        try {
            String message = buildMessage(signal, quote);
            String url = "https://api.telegram.org/bot%s/sendMessage".formatted(properties.token());

            restClient.post()
                    .uri(url)
                    .body(Map.of(
                            "chat_id", properties.defaultChatId(),
                            "text", message,
                            "parse_mode", "MarkdownV2"
                    ))
                    .retrieve()
                    .toBodilessEntity();

            return new NotificationEvent(null, signal.id(), NotificationEvent.Channel.TELEGRAM,
                    NotificationEvent.Status.SENT, Instant.now(), null);
        } catch (Exception e) {
            log.error("Telegram-Versand fuer Signal {} fehlgeschlagen: {}", signal.symbol(), e.getMessage());
            return new NotificationEvent(null, signal.id(), NotificationEvent.Channel.TELEGRAM,
                    NotificationEvent.Status.FAILED, Instant.now(), e.getMessage());
        }
    }

    private String buildMessage(TradingSignal signal, Quote quote) {
        Percentage change = quote.changeFromPreviousClose();
        String sign = change.isPositive() ? "+" : "";
        String emoji = switch (signal.type()) {
            case BUY -> "\uD83D\uDFE2";
            case SELL -> "\uD83D\uDD34";
            case HOLD -> "\u26AA";
        };

        Optional<WatchlistItem> watchlistItem = watchlistRepository.findBySymbol(signal.symbol());

        StringBuilder sb = new StringBuilder();
        sb.append(emoji).append(" *").append(escapeMarkdown(signal.type().name())).append("* \\- ")
                .append(escapeMarkdown(signal.symbol().value())).append("\n\n");
        sb.append("*Kurs:* ").append(escapeMarkdown(quote.current().toString()))
                .append(" \\(").append(escapeMarkdown(sign + change)).append("\\)\n");
        sb.append("*Konfidenz:* ").append(escapeMarkdown("%.0f%%".formatted(signal.confidence() * 100))).append("\n");

        watchlistItem.ifPresent(item -> {
            if (item.isin() != null && !item.isin().isBlank()) {
                sb.append("*ISIN:* ").append(escapeMarkdown(item.isin())).append("\n");
            }
            if (item.wkn() != null && !item.wkn().isBlank()) {
                sb.append("*WKN:* ").append(escapeMarkdown(item.wkn())).append("\n");
            }
        });

        sb.append("\n").append(escapeMarkdown(signal.reasoning())).append("\n");

        if (!signal.riskFlags().isEmpty()) {
            sb.append("\n*Risikohinweise:* ").append(escapeMarkdown(String.join(", ", signal.riskFlags()))).append("\n");
        }

        sb.append("\n_Dies ist eine automatisiert generierte, generische Information und keine ")
                .append("personalisierte Anlageberatung\\._\n");
        sb.append("\n\uD83D\uDD53 ").append(escapeMarkdown(TIMESTAMP_FORMATTER.format(Instant.now())));

        return sb.toString();
    }

    /**
     * Telegram MarkdownV2 erfordert das Escapen diverser Sonderzeichen.
     * Siehe: https://core.telegram.org/bots/api#markdownv2-style
     */
    private String escapeMarkdown(String input) {
        if (input == null) {
            return "";
        }
        return input.replaceAll("([_*\\[\\]()~`>#+\\-=|{}.!])", "\\\\$1");
    }
}
