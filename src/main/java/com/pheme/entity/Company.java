package com.pheme.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.LocalDate;

@Entity
public class Company {

    @Id
    private String ticker;
    private String name;
    private String sector;
    private String subIndustry;
    private String headquarters;
    private LocalDate sp500added;
    private String cik;
    private Integer founded;

    private String exchange;
    private Long marketCap;
    private String website;
    private String description;
    private String logoUrl;
}
