package com.pheme.provider.kalshi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
public class KalshiSeriesResponse {
    private String ticker;

    private String title;

    private String category;

    private String frequency;

    private List<String> tags;

    private List<KalshiSettlementSource> settlementSources;

    @JsonProperty("contract_url")
    private String contractUrl;

    @JsonProperty("contract_terms_url")
    private String contractTermsUrl;

    private String feeType;

    private Double feeMultiplier;

    private List<String> additionalProhibitions;

    private Map<String, Object> productMetadata;

    @JsonProperty("volume_fp")
    private String volumeFP;

    @JsonProperty("last_updated_ts")
    private OffsetDateTime lastUpdatedTS;
}
