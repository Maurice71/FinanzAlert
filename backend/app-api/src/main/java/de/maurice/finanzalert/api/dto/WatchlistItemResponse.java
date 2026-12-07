package de.maurice.finanzalert.api.dto;

import de.maurice.finanzalert.domain.model.WatchlistItem;

import java.time.Instant;

public record WatchlistItemResponse(
        Long id,
        String symbol,
        boolean active,
        Instant addedAt,
        String isin,
        String wkn
) {
    public static WatchlistItemResponse from(WatchlistItem item) {
        return new WatchlistItemResponse(
                item.id(),
                item.symbol().value(),
                item.active(),
                item.addedAt(),
                item.isin(),
                item.wkn()
        );
    }
}
