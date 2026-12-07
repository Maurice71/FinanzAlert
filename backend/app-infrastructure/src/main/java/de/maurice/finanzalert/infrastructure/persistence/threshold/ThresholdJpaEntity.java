package de.maurice.finanzalert.infrastructure.persistence.threshold;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "threshold_rule")
public class ThresholdJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "min_absolute_change", nullable = false)
    private BigDecimal minAbsoluteChange;

    @Column(nullable = false)
    private boolean active;

    protected ThresholdJpaEntity() {
        // fuer JPA
    }

    public ThresholdJpaEntity(String name, BigDecimal minAbsoluteChange, boolean active) {
        this.name = name;
        this.minAbsoluteChange = minAbsoluteChange;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getMinAbsoluteChange() {
        return minAbsoluteChange;
    }

    public boolean isActive() {
        return active;
    }
}
