package de.maurice.finanzalert.infrastructure.persistence.scanrun;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface SpringDataScanRunRepository extends JpaRepository<ScanRunJpaEntity, Long> {

    Optional<ScanRunJpaEntity> findByRunDate(LocalDate runDate);
}
