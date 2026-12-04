package com.pheme.provider.kalshi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class KalshiEventResponse {
    @JsonProperty("event_ticker")
    private String eventTicker;

    @JsonProperty("series_ticker")
    private String seriesTicker;

    private String title;

    @JsonProperty("sub_title")
    private String subTitle;

    @JsonProperty("collateral_return_type")
    private String collateralReturnType;

    @JsonProperty("mutually_exclusive")
    private Boolean mutuallyExclusive;

    @JsonProperty("available_on_brokers")
    private Boolean availableOnBrokers;

    @JsonProperty("settlement_sources")
    private List<KalshiSettlementSource> settlementSources;

    private String category;

    @JsonProperty("strike_date")
    private OffsetDateTime strikeDate;

    @JsonProperty("strike_period")
    private String strikePeriod;

    private List<KalshiMarketResponse> markets;

    @JsonProperty("product_metadata")
    private Map<String, Object> productMetadata;

    @JsonProperty("last_updated_ts")
    private OffsetDateTime lastUpdatedTs;

    @JsonProperty("fee_type_override")
    private String feeTypeOverride;

    @JsonProperty("fee_multiplier_override")
    private Double feeMultiplierOverride;

    @JsonProperty("exchange_index")
    private Integer exchangeIndex;
}