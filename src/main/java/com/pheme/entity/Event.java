package com.pheme.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Getter
@Setter
public class Event {

    @Id
    private String eventTicker;

    private String title;

    private String description;

    private BigDecimal yesPrice;

    private BigDecimal noPrice;

    private OffsetDateTime lastUpdated;
}