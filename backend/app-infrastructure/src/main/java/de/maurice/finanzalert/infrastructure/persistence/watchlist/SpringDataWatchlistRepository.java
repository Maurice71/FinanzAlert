package de.maurice.finanzalert.infrastructure.persistence.watchlist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataWatchlistRepository extends JpaRepository<WatchlistJpaEntity, Long> {

    List<WatchlistJpaEntity> findAllByActiveTrue();

    Optional<WatchlistJpaEntity> findBySymbol(String symbol);
}
