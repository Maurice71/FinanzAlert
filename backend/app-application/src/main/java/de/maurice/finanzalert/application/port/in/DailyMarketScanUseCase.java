package de.maurice.finanzalert.application.port.in;

public interface DailyMarketScanUseCase {

    ScanResult execute();

    record ScanResult(int candidatesScanned, int signalsGenerated, int notificationsSent) {
    }
}
