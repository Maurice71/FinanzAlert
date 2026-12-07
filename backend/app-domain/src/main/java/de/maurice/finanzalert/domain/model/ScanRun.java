package de.maurice.finanzalert.domain.model;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Protokoll eines boersentaeglichen Scan-Laufs. Dient primaer der Idempotenz:
 * Vor jedem Lauf wird geprueft, ob fuer runDate bereits ein COMPLETED-Eintrag
 * existiert, um doppelte Benachrichtigungen bei Scheduler-Retries zu verhindern.
 */
public record ScanRun(
        Long id,
        LocalDate runDate,
        Status status,
        Instant startedAt,
        Instant finishedAt,
        int candidatesScanned,
        int signalsGenerated
) {

    public enum Status {
        RUNNING, COMPLETED, FAILED
    }
}
