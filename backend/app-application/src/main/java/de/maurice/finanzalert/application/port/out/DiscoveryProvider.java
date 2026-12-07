package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.vo.Symbol;

import java.util.List;

/**
 * Port fuer die taegliche Entdeckung potenziell interessanter Symbole
 * (z. B. Top Gainers/Losers/Most Active). Implementiert durch Alpha Vantage.
 */
public interface DiscoveryProvider {

    List<Symbol> findTodaysCandidates();
}
