package de.maurice.finanzalert.infrastructure.persistence.watchlist;

import de.maurice.finanzalert.application.port.out.WatchlistRepository;
import de.maurice.finanzalert.domain.model.WatchlistItem;
import de.maurice.finanzalert.domain.vo.Symbol;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
public class WatchlistRepositoryAdapter implements WatchlistRepository {

    private final SpringDataWatchlistRepository jpaRepository;

    public WatchlistRepositoryAdapter(SpringDataWatchlistRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<WatchlistItem> findAllActive() {
        return jpaRepository.findAllByActiveTrue().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<WatchlistItem> findBySymbol(Symbol symbol) {
        return jpaRepository.findBySymbol(symbol.value()).map(this::toDomain);
    }

    @Override
    public WatchlistItem save(Symbol symbol, String isin, String wkn) {
        WatchlistJpaEntity entity = new WatchlistJpaEntity(symbol.value(), true, Instant.now(), isin, wkn);
        WatchlistJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private WatchlistItem toDomain(WatchlistJpaEntity entity) {
        return new WatchlistItem(
                entity.getId(),
                Symbol.of(entity.getSymbol()),
                entity.isActive(),
                entity.getAddedAt(),
                entity.getIsin(),
                entity.getWkn()
        );
    }
}
