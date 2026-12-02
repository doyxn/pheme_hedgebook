package com.pheme.provider.polymarket.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/*
models a market returned by the Polymarket Gamma API ("GET /markets", "GET /markets/{id}")
outcomes, outcomePrices and clobTokenIds are JSON-encoded string arrays, e.g. "[\"Yes\", \"No\"]"
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PolymarketMarketDTO {
    private String id;
    private String question;
    private String conditionId;
    private String slug;
    private String description;
    private String category;
    private String image;
    private String icon;
    private String outcomes;
    private String outcomePrices;
    private String clobTokenIds;
    private BigDecimal volume;
    private BigDecimal volume24hr;
    private BigDecimal liquidity;
    private BigDecimal lastTradePrice;
    private BigDecimal bestBid;
    private BigDecimal bestAsk;
    private Boolean active;
    private Boolean closed;
    private Boolean archived;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
