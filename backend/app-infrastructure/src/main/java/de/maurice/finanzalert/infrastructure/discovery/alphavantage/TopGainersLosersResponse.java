package de.maurice.finanzalert.infrastructure.discovery.alphavantage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TopGainersLosersResponse(
        @JsonProperty("top_gainers") List<TickerEntry> topGainers,
        @JsonProperty("top_losers") List<TickerEntry> topLosers,
        @JsonProperty("most_actively_traded") List<TickerEntry> mostActivelyTraded
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TickerEntry(String ticker) {
    }
}
