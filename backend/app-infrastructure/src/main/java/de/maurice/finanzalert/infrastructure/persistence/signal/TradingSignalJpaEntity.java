package de.maurice.finanzalert.infrastructure.persistence.signal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "trading_signal")
public class TradingSignalJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Type type;

    // DB-Spalte ist NUMERIC(4,3) (exakte Dezimalstellen statt Gleitkomma);
    // ohne explizites Mapping erwartet Hibernate fuer double float(53).
    @JdbcTypeCode(SqlTypes.NUMERIC)
    @Column(nullable = false, precision = 4, scale = 3)
    private double confidence;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reasoning;

    @Column(name = "risk_flags", columnDefinition = "TEXT")
    private String riskFlags;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;

    protected TradingSignalJpaEntity() {
        // fuer JPA
    }

    public TradingSignalJpaEntity(String symbol, Type type, double confidence, String reasoning,
                                   String riskFlags, Instant generatedAt) {
        this.symbol = symbol;
        this.type = type;
        this.confidence = confidence;
        this.reasoning = reasoning;
        this.riskFlags = riskFlags;
        this.generatedAt = generatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public Type getType() {
        return type;
    }

    public double getConfidence() {
        return confidence;
    }

    public String getReasoning() {
        return reasoning;
    }

    public String getRiskFlags() {
        return riskFlags;
    }

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public enum Type {
        BUY, SELL, HOLD
    }
}
