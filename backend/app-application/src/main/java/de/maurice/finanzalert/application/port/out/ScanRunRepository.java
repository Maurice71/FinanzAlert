package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.model.ScanRun;

import java.time.LocalDate;
import java.util.Optional;

public interface ScanRunRepository {

    Optional<ScanRun> findByRunDate(LocalDate runDate);

    ScanRun save(ScanRun scanRun);
}
