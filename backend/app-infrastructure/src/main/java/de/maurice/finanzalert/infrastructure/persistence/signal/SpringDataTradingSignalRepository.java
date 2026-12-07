package de.maurice.finanzalert.infrastructure.persistence.signal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface SpringDataTradingSignalRepository extends JpaRepository<TradingSignalJpaEntity, Long> {

    List<TradingSignalJpaEntity> findAllByOrderByGeneratedAtDesc(Pageable pageable);
}
