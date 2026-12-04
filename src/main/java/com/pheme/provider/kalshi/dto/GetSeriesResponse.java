package com.pheme.provider.kalshi.dto;

import lombok.Getter;
import lombok.Setter;

/*
models the response from "GET /series/{series_ticker}"
 */
@Getter
@Setter
public class GetSeriesResponse {
    private KalshiSeriesResponse series;
}
