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
@Table(name = "polymarket_event")
@Getter
@Setter
public class PolymarketEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String polymarketId;

    private String ticker;

    private String slug;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String category;

    @Column(columnDefinition = "TEXT")
    private String tags;

    private Boolean active;

    private Boolean closed;

    @Column(precision = 24, scale = 6)
    private BigDecimal liquidity;

    @Column(precision = 24, scale = 6)
    private BigDecimal volume;

    @Column(precision = 24, scale = 6)
    private BigDecimal openInterest;

    private OffsetDateTime startDate;

    private OffsetDateTime endDate;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}
