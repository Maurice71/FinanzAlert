package de.maurice.finanzalert.infrastructure.marketdata.twelvedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Twelve Data liefert numerische Felder als Strings (API-Eigenheit) - daher
 * werden hier bewusst Strings gemappt und erst im Client in Double geparst.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TwelveDataQuoteResponse(
        String symbol,
        String close,
        String previous_close,
        String high,
        String low,
        String open
) {
}
