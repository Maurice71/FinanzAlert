package de.maurice.finanzalert.infrastructure.persistence.threshold;

import de.maurice.finanzalert.application.port.out.ThresholdRepository;
import de.maurice.finanzalert.domain.model.Threshold;
import de.maurice.finanzalert.domain.vo.Percentage;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ThresholdRepositoryAdapter implements ThresholdRepository {

    private final SpringDataThresholdRepository jpaRepository;

    public ThresholdRepositoryAdapter(SpringDataThresholdRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Threshold> findAllActive() {
        return jpaRepository.findAllByActiveTrue().stream()
                .map(e -> new Threshold(e.getId(), e.getName(), new Percentage(e.getMinAbsoluteChange()), e.isActive()))
                .toList();
    }
}
