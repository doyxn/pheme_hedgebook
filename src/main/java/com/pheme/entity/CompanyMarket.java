package com.pheme.entity;

import jakarta.persistence.Entity;
import lombok.Getter;

import java.util.List;

@Entity
@Getter
public class CompanyMarket {

    protected Company company;
    protected List<Market> marketList;
}