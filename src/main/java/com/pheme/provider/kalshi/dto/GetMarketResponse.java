package com.pheme.provider.kalshi.dto;

import lombok.Getter;
import lombok.Setter;

/*
models the response from "GET /markets/{ticker}"
 */
@Getter
@Setter
public class GetMarketResponse {
    private KalshiMarketResponse market;
}
