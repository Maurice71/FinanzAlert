package de.maurice.finanzalert.infrastructure.persistence.signal;

import de.maurice.finanzalert.application.port.out.TradingSignalRepository;
import de.maurice.finanzalert.domain.model.TradingSignal;
import de.maurice.finanzalert.domain.vo.Symbol;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class TradingSignalRepositoryAdapter implements TradingSignalRepository {

    private final SpringDataTradingSignalRepository jpaRepository;

    public TradingSignalRepositoryAdapter(SpringDataTradingSignalRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public TradingSignal save(TradingSignal signal) {
        TradingSignalJpaEntity entity = new TradingSignalJpaEntity(
                signal.symbol().value(),
                TradingSignalJpaEntity.Type.valueOf(signal.type().name()),
                signal.confidence(),
                signal.reasoning(),
                String.join(",", signal.riskFlags()),
                signal.generatedAt()
        );
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<TradingSignal> findMostRecent(int limit) {
        return jpaRepository.findAllByOrderByGeneratedAtDesc(PageRequest.of(0, limit)).stream()
                .map(this::toDomain)
                .toList();
    }

    private TradingSignal toDomain(TradingSignalJpaEntity entity) {
        List<String> riskFlags = entity.getRiskFlags() == null || entity.getRiskFlags().isBlank()
                ? List.of()
                : Arrays.asList(entity.getRiskFlags().split(","));
        return new TradingSignal(
                entity.getId(),
                Symbol.of(entity.getSymbol()),
                TradingSignal.SignalType.valueOf(entity.getType().name()),
                entity.getConfidence(),
                entity.getReasoning(),
                riskFlags,
                entity.getGeneratedAt()
        );
    }
}
