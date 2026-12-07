package de.maurice.finanzalert.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddWatchlistItemRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z0-9.\\-]{1,10}$", message = "Symbol hat ein ungueltiges Format")
        String symbol,

        @Pattern(regexp = "^[A-Za-z0-9]{12}$", message = "ISIN muss aus 12 alphanumerischen Zeichen bestehen")
        String isin,

        @Pattern(regexp = "^[A-Za-z0-9]{6}$", message = "WKN muss aus 6 alphanumerischen Zeichen bestehen")
        String wkn
) {
}
