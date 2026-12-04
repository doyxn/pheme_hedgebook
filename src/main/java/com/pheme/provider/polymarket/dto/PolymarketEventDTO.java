package com.pheme.provider.polymarket.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/*
models an event returned by the Polymarket Gamma API ("GET /events", "GET /events/{id}")
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class PolymarketEventDTO {
    private String id;
    private String ticker;
    private String slug;
    private String title;
    private String description;
    private String category;
    private String image;
    private String icon;
    private Boolean active;
    private Boolean closed;
    private Boolean archived;
    private BigDecimal liquidity;
    private BigDecimal volume;
    private BigDecimal volume24hr;
    private BigDecimal openInterest;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private List<PolymarketTagDTO> tags;
    private List<PolymarketMarketDTO> markets;
}
