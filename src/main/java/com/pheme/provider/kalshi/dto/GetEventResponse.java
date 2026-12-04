package com.pheme.provider.kalshi.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/*
models the response from "GET /events/{event_ticker}"
 */
@Getter
@Setter
public class GetEventResponse {
    private KalshiEventResponse event;
    private List<KalshiMarketResponse> markets;
}
