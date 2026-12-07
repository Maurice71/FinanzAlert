package de.maurice.finanzalert.infrastructure.persistence.watchlist;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "watchlist_item")
public class WatchlistJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String symbol;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "added_at", nullable = false)
    private Instant addedAt;

    @Column(length = 12)
    private String isin;

    @Column(length = 6)
    private String wkn;

    protected WatchlistJpaEntity() {
        // fuer JPA
    }

    public WatchlistJpaEntity(String symbol, boolean active, Instant addedAt, String isin, String wkn) {
        this.symbol = symbol;
        this.active = active;
        this.addedAt = addedAt;
        this.isin = isin;
        this.wkn = wkn;
    }

    public Long getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getAddedAt() {
        return addedAt;
    }

    public String getIsin() {
        return isin;
    }

    public String getWkn() {
        return wkn;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
