package de.maurice.finanzalert.api.controller;

import de.maurice.finanzalert.application.port.in.DailyMarketScanUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Interner Endpunkt, der von einem externen Scheduler (z. B. cron-job.org,
 * GitHub Actions Cron oder ein Cloud-Scheduler im Free-Tier) boersentaeglich
 * aufgerufen wird. Durch ein Shared Secret geschuetzt, da der Endpunkt nicht
 * oeffentlich ohne Authentifizierung erreichbar sein soll.
 */
@RestController
@RequestMapping("/internal/jobs")
public class ScheduledJobController {

    private final DailyMarketScanUseCase dailyMarketScanUseCase;
    private final String sharedSecret;

    public ScheduledJobController(
            DailyMarketScanUseCase dailyMarketScanUseCase,
            @Value("${scheduler.shared-secret}") String sharedSecret
    ) {
        this.dailyMarketScanUseCase = dailyMarketScanUseCase;
        this.sharedSecret = sharedSecret;
    }

    @PostMapping("/daily-scan")
    public ResponseEntity<DailyMarketScanUseCase.ScanResult> triggerDailyScan(
            @RequestHeader("X-Scheduler-Token") String token
    ) {
        if (!sharedSecret.equals(token)) {
            return ResponseEntity.status(403).build();
        }
        DailyMarketScanUseCase.ScanResult result = dailyMarketScanUseCase.execute();
        return ResponseEntity.accepted().body(result);
    }
}
