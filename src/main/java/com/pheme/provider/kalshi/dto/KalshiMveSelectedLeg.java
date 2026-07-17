package com.pheme.provider.kalshi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KalshiMveSelectedLeg {

    @JsonProperty("event_ticker")
    private String eventTicker;

    @JsonProperty("market_ticker")
    private String marketTicker;

    private String side;

    @JsonProperty("yes_settlement_value_dollars")
    private String yesSettlementValueDollars;

}
