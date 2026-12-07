package de.maurice.finanzalert.application.port.out;

import de.maurice.finanzalert.domain.model.Threshold;

import java.util.List;

public interface ThresholdRepository {

    List<Threshold> findAllActive();
}
