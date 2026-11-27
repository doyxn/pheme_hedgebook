package com.pheme.provider.kalshi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class KalshiEventDTO {

    @JsonProperty("event_ticker")
    private String eventTicker;

    @JsonProperty("title")
    private String title;

    @JsonProperty("category")
    private String category;

    @JsonProperty("status")
    private String status;

    @JsonProperty("series_ticker")
    private String seriesTicker;

    @JsonProperty("created_time")
    private OffsetDateTime createdTime;

    @JsonProperty("close_time")
    private OffsetDateTime closeTime;
}
