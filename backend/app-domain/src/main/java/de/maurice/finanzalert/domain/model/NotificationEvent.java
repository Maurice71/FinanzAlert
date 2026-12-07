package de.maurice.finanzalert.domain.model;

import java.time.Instant;

/**
 * Protokoll-Eintrag fuer eine versendete (oder fehlgeschlagene) Benachrichtigung.
 */
public record NotificationEvent(
        Long id,
        Long tradingSignalId,
        Channel channel,
        Status status,
        Instant sentAt,
        String errorMessage
) {

    public enum Channel {
        TELEGRAM, EMAIL
    }

    public enum Status {
        SENT, FAILED, SKIPPED
    }
}
