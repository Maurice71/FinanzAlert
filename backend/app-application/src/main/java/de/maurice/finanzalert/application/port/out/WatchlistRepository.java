package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.model.WatchlistItem;
import de.maurice.finanzalert.domain.vo.Symbol;

import java.util.List;
import java.util.Optional;

public interface WatchlistRepository {

    List<WatchlistItem> findAllActive();

    Optional<WatchlistItem> findBySymbol(Symbol symbol);

    WatchlistItem save(Symbol symbol, String isin, String wkn);

    void deleteById(Long id);
}
