package com.pheme.provider.kalshi.mapper;

import com.pheme.entity.KalshiMarket;
import com.pheme.entity.Market;
import com.pheme.provider.kalshi.dto.KalshiMarketResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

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

    public void updateMarket(KalshiMarket entity, KalshiMarketResponse dto) {
        entity.setTicker(dto.getTicker());
        entity.setEventTicker(dto.getEventTicker());
        entity.setMarketType(dto.getMarketType());
        entity.setTitle(dto.getTitle());
        entity.setSubtitle(dto.getSubtitle());
        entity.setYesSubTitle(dto.getYesSubTitle());
        entity.setNoSubTitle(dto.getNoSubTitle());
        entity.setStatus(dto.getStatus());
        entity.setResult(dto.getResult());
        entity.setYesBid(toDecimal(dto.getYesBidDollars()));
        entity.setYesAsk(toDecimal(dto.getYesAskDollars()));
        entity.setNoBid(toDecimal(dto.getNoBidDollars()));
        entity.setNoAsk(toDecimal(dto.getNoAskDollars()));
        entity.setLastPrice(toDecimal(dto.getLastPriceDollars()));
        entity.setVolume(toDecimal(dto.getVolumeFp()));
        entity.setVolume24h(toDecimal(dto.getVolume24hFp()));
        entity.setOpenInterest(toDecimal(dto.getOpenInterestFp()));
        entity.setLiquidity(toDecimal(dto.getLiquidityDollars()));
        entity.setRulesPrimary(dto.getRulesPrimary());
        entity.setOpenTime(dto.getOpenTime());
        entity.setCloseTime(dto.getCloseTime());
        entity.setExpirationTime(dto.getExpirationTime() != null ? dto.getExpirationTime() : dto.getExpectedExpirationTime());
    }

    public BigDecimal toDecimal(String fixedPoint) {
        if (fixedPoint == null || fixedPoint.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(fixedPoint.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
