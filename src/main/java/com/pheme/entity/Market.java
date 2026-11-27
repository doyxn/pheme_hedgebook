package com.pheme.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Market {

    private String exchange;

    private String ticker;

    private String title;

    private String eventTicker;

    private String volume;

}