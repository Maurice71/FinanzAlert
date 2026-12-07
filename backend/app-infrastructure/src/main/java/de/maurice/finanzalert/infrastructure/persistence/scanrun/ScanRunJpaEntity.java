package de.maurice.finanzalert.infrastructure.persistence.scanrun;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "scan_run")
public class ScanRunJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "run_date", nullable = false, unique = true)
    private LocalDate runDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "candidates_scanned", nullable = false)
    private int candidatesScanned;

    @Column(name = "signals_generated", nullable = false)
    private int signalsGenerated;

    protected ScanRunJpaEntity() {
        // fuer JPA
    }

    public ScanRunJpaEntity(LocalDate runDate, Status status, Instant startedAt, Instant finishedAt,
                             int candidatesScanned, int signalsGenerated) {
        this.runDate = runDate;
        this.status = status;
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
        this.candidatesScanned = candidatesScanned;
        this.signalsGenerated = signalsGenerated;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getRunDate() {
        return runDate;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public int getCandidatesScanned() {
        return candidatesScanned;
    }

    public int getSignalsGenerated() {
        return signalsGenerated;
    }

    public enum Status {
        RUNNING, COMPLETED, FAILED
    }
}
