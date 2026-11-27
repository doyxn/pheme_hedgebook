package com.pheme.provider.kalshi.mapper;

import com.pheme.entity.Market;
import com.pheme.provider.kalshi.dto.KalshiMarketResponse;
import org.springframework.stereotype.Component;

@Component
public class MarketMapper {

    public Market toMarketEntity(KalshiMarketResponse dto) {
        Market market = new Market();
            market.setExchange("Kalshi");
            market.setTicker(dto.getTicker());
            market.setTitle(dto.getTitle());
            market.setEventTicker(dto.getEventTicker());
            market.setVolume(dto.getVolumeFp());
        return market;
    }
}
