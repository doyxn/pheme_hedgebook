package com.pheme.provider.kalshi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
public class KalshiMarketDTO {

    @JsonProperty("ticker")
    private String ticker;

    @JsonProperty("event_ticker")
    private String eventTicker;

    @JsonProperty("title")
    private String title;

    @JsonProperty("subtitle")
    private String subtitle;

    @JsonProperty("yes_price")
    private BigDecimal yesPrice;

    @JsonProperty("no_price")
    private BigDecimal noPrice;

    @JsonProperty("volume")
    private BigDecimal volume;

    @JsonProperty("open_interest")
    private BigDecimal openInterest;

    @JsonProperty("status")
    private String status;

    @JsonProperty("close_time")
    private OffsetDateTime closeTime;
}
