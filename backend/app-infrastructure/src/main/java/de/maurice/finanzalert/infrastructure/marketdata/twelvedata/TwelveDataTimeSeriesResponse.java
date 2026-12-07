package de.maurice.finanzalert.infrastructure.marketdata.twelvedata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TwelveDataTimeSeriesResponse(Meta meta, List<Value> values, String status) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Meta(String symbol, String interval, String currency) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Value(String datetime, String open, String high, String low, String close, String volume) {
    }
}
