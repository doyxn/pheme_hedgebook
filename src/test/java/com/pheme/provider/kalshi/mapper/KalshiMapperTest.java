package com.pheme.provider.kalshi.mapper;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.entity.Market;
import com.pheme.provider.kalshi.dto.KalshiEventResponse;
import com.pheme.provider.kalshi.dto.KalshiMarketResponse;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class KalshiMapperTest {

    private final EventMapper eventMapper = new EventMapper();
    private final MarketMapper marketMapper = new MarketMapper();

    @Test
    void updateEventCopiesFields() {
        KalshiEventResponse dto = new KalshiEventResponse();
        dto.setEventTicker("KXELONMARS-99");
        dto.setSeriesTicker("KXELONMARS");
        dto.setTitle("Will Elon Musk visit Mars?");
        dto.setSubTitle("Before 2099");
        dto.setCategory("Science and Technology");
        dto.setMutuallyExclusive(false);
        dto.setLastUpdatedTs(OffsetDateTime.parse("2026-11-30T23:22:10Z"));

        KalshiEvent entity = new KalshiEvent();
        eventMapper.updateEvent(entity, dto);

        assertThat(entity.getEventTicker()).isEqualTo("KXELONMARS-99");
        assertThat(entity.getSeriesTicker()).isEqualTo("KXELONMARS");
        assertThat(entity.getTitle()).isEqualTo("Will Elon Musk visit Mars?");
        assertThat(entity.getSubTitle()).isEqualTo("Before 2099");
        assertThat(entity.getMutuallyExclusive()).isFalse();
        assertThat(entity.getLastUpdatedTs()).isEqualTo(OffsetDateTime.parse("2026-11-30T23:22:10Z"));
    }

    @Test
    void updateMarketParsesFixedPointStrings() {
        KalshiMarketResponse dto = new KalshiMarketResponse();
        dto.setTicker("KXELONMARS-99");
        dto.setStatus("active");
        dto.setYesBidDollars("0.1000");
        dto.setYesAskDollars("0.1200");
        dto.setNoBidDollars("0.8800");
        dto.setNoAskDollars("0.9000");
        dto.setLastPriceDollars("0.0015");
        dto.setVolumeFp("128403.54");
        dto.setOpenInterestFp("39849.84");
        dto.setExpectedExpirationTime(OffsetDateTime.parse("2099-08-01T15:00:00Z"));

        KalshiMarket entity = new KalshiMarket();
        marketMapper.updateMarket(entity, dto);

        assertThat(entity.getStatus()).isEqualTo("active");
        assertThat(entity.getYesBid()).isEqualByComparingTo("0.10");
        assertThat(entity.getYesAsk()).isEqualByComparingTo("0.12");
        assertThat(entity.getNoBid()).isEqualByComparingTo("0.88");
        assertThat(entity.getNoAsk()).isEqualByComparingTo("0.90");
        assertThat(entity.getLastPrice()).isEqualByComparingTo("0.0015");
        assertThat(entity.getVolume()).isEqualByComparingTo("128403.54");
        assertThat(entity.getOpenInterest()).isEqualByComparingTo("39849.84");
        assertThat(entity.getExpirationTime()).isEqualTo(OffsetDateTime.parse("2099-08-01T15:00:00Z"));
    }

    @Test
    void toDecimalHandlesNullBlankAndInvalidInput() {
        assertThat(marketMapper.toDecimal(null)).isNull();
        assertThat(marketMapper.toDecimal(" ")).isNull();
        assertThat(marketMapper.toDecimal("abc")).isNull();
        assertThat(marketMapper.toDecimal("0.5600")).isEqualByComparingTo("0.56");
    }

    @Test
    void toMarketEntityMapsToGenericMarket() {
        KalshiMarketResponse dto = new KalshiMarketResponse();
        dto.setTicker("M1");
        dto.setTitle("Title");
        dto.setEventTicker("E1");
        dto.setVolumeFp("10.00");

        Market market = marketMapper.toMarketEntity(dto);

        assertThat(market.getExchange()).isEqualTo("Kalshi");
        assertThat(market.getTicker()).isEqualTo("M1");
        assertThat(market.getVolume()).isEqualTo("10.00");
    }
}
