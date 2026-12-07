package de.maurice.finanzalert.domain.model;

import de.maurice.finanzalert.domain.vo.Symbol;

import java.time.Instant;

/**
 * Manuell gepflegtes Watchlist-Item. ISIN/WKN sind optional und werden
 * ausschliesslich hier manuell erfasst (keine automatische Anreicherung ueber
 * Discovery-Kandidaten moeglich, da oeffentliche APIs wie OpenFIGI keine
 * ISIN/CUSIP/SEDOL liefern - Bloomberg-Lizenzbeschraenkung).
 */
public record WatchlistItem(
        Long id,
        Symbol symbol,
        boolean active,
        Instant addedAt,
        String isin,
        String wkn
) {
}
