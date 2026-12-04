package com.pheme.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "kalshi_market")
@Getter
@Setter
public class KalshiMarket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String ticker;

    private String eventTicker;

    private String marketType;

    @Column(columnDefinition = "TEXT")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String subtitle;

    @Column(columnDefinition = "TEXT")
    private String yesSubTitle;

    @Column(columnDefinition = "TEXT")
    private String noSubTitle;

    private String status;

    private String result;

    @Column(precision = 19, scale = 6)
    private BigDecimal yesBid;

    @Column(precision = 19, scale = 6)
    private BigDecimal yesAsk;

    @Column(precision = 19, scale = 6)
    private BigDecimal noBid;

    @Column(precision = 19, scale = 6)
    private BigDecimal noAsk;

    @Column(precision = 19, scale = 6)
    private BigDecimal lastPrice;

    @Column(precision = 24, scale = 4)
    private BigDecimal volume;

    @Column(precision = 24, scale = 4)
    private BigDecimal volume24h;

    @Column(precision = 24, scale = 4)
    private BigDecimal openInterest;

    @Column(precision = 24, scale = 4)
    private BigDecimal liquidity;

    @Column(columnDefinition = "TEXT")
    private String rulesPrimary;

    private OffsetDateTime openTime;

    private OffsetDateTime closeTime;

    private OffsetDateTime expirationTime;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private KalshiEvent event;
}
