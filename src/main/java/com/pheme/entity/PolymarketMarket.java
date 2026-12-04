package com.pheme.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "polymarket_market")
@Getter
@Setter
public class PolymarketMarket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String polymarketId;

    private String eventPolymarketId;

    private String conditionId;

    private String slug;

    @Column(columnDefinition = "TEXT")
    private String question;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String outcomes;

    private String outcomePrices;

    @Column(precision = 19, scale = 6)
    private BigDecimal yesPrice;

    @Column(precision = 19, scale = 6)
    private BigDecimal noPrice;

    @Column(precision = 19, scale = 6)
    private BigDecimal lastTradePrice;

    @Column(precision = 19, scale = 6)
    private BigDecimal bestBid;

    @Column(precision = 19, scale = 6)
    private BigDecimal bestAsk;

    @Column(precision = 24, scale = 6)
    private BigDecimal volume;

    @Column(precision = 24, scale = 6)
    private BigDecimal liquidity;

    private Boolean active;

    private Boolean closed;

    private OffsetDateTime startDate;

    private OffsetDateTime endDate;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}
