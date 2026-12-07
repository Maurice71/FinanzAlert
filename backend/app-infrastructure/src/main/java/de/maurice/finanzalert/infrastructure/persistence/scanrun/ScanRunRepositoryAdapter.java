package de.maurice.finanzalert.infrastructure.persistence.scanrun;

import de.maurice.finanzalert.application.port.out.ScanRunRepository;
import de.maurice.finanzalert.domain.model.ScanRun;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
public class ScanRunRepositoryAdapter implements ScanRunRepository {

    private final SpringDataScanRunRepository jpaRepository;

    public ScanRunRepositoryAdapter(SpringDataScanRunRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<ScanRun> findByRunDate(LocalDate runDate) {
        return jpaRepository.findByRunDate(runDate).map(this::toDomain);
    }

    @Override
    public ScanRun save(ScanRun scanRun) {
        ScanRunJpaEntity entity = new ScanRunJpaEntity(
                scanRun.runDate(),
                ScanRunJpaEntity.Status.valueOf(scanRun.status().name()),
                scanRun.startedAt(),
                scanRun.finishedAt(),
                scanRun.candidatesScanned(),
                scanRun.signalsGenerated()
        );
        ScanRunJpaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    private ScanRun toDomain(ScanRunJpaEntity entity) {
        return new ScanRun(
                entity.getId(),
                entity.getRunDate(),
                ScanRun.Status.valueOf(entity.getStatus().name()),
                entity.getStartedAt(),
                entity.getFinishedAt(),
                entity.getCandidatesScanned(),
                entity.getSignalsGenerated()
        );
    }
}
