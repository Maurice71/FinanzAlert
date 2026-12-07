package de.maurice.finanzalert.infrastructure.persistence.threshold;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataThresholdRepository extends JpaRepository<ThresholdJpaEntity, Long> {

    List<ThresholdJpaEntity> findAllByActiveTrue();
}
