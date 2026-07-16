package com.pheme.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KalshiMarketResponse {

    protected String ticker;
    protected String title;
    protected String status;
    protected String eventTicker;
    protected String volume;
}
