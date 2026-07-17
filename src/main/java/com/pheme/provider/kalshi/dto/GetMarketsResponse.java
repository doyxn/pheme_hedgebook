package com.pheme.provider.kalshi.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
/*
models the response from "GET /markets"
 */
public class GetMarketsResponse {
    private List<KalshiMarketResponse> markets;
    private String cursor;
}
