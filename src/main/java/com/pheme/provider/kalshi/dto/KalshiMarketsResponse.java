package com.pheme.provider.kalshi.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class KalshiMarketsResponse {
    private List<KalshiMarketDTO> markets;
}
