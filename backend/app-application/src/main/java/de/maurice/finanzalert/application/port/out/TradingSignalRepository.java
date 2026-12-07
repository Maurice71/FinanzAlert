package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.model.TradingSignal;

import java.util.List;

/**
 * Port zur Persistierung generierter Signale (fuer die Signal-History-Ansicht
 * im Frontend). Jedes generierte Signal wird gespeichert, nicht nur actionable.
 */
public interface TradingSignalRepository {

    TradingSignal save(TradingSignal signal);

    List<TradingSignal> findMostRecent(int limit);
}
