package com.pheme.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "kalshi_event")
@Getter
@Setter
public class KalshiEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String eventTicker;

    private String seriesTicker;

    @Column(columnDefinition = "TEXT")
    private String title;

    @Column(columnDefinition = "TEXT")
    private String subTitle;

    private String category;

    private Boolean mutuallyExclusive;

    private OffsetDateTime strikeDate;

    private String strikePeriod;

    private OffsetDateTime lastUpdatedTs;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;
}
