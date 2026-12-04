package com.pheme.provider.polymarket.mapper;

import com.pheme.entity.PolymarketEvent;
import com.pheme.entity.PolymarketMarket;
import com.pheme.provider.polymarket.dto.PolymarketEventDTO;
import com.pheme.provider.polymarket.dto.PolymarketMarketDTO;
import com.pheme.provider.polymarket.dto.PolymarketTagDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PolymarketMapperTest {

    private final PolymarketMapper mapper = new PolymarketMapper();

    @Test
    void updateEventCopiesFieldsAndJoinsTagLabels() {
        PolymarketTagDTO crypto = new PolymarketTagDTO();
        crypto.setLabel("Crypto");
        PolymarketTagDTO ipo = new PolymarketTagDTO();
        ipo.setLabel("IPO");
        PolymarketEventDTO dto = new PolymarketEventDTO();
        dto.setId("16183");
        dto.setTicker("kraken-ipo");
        dto.setSlug("kraken-ipo");
        dto.setTitle("Kraken IPO?");
        dto.setActive(true);
        dto.setClosed(false);
        dto.setVolume(new BigDecimal("1640541.19"));
        dto.setEndDate(OffsetDateTime.parse("2028-01-01T04:59:00Z"));
        dto.setTags(List.of(crypto, ipo));

        PolymarketEvent entity = new PolymarketEvent();
        mapper.updateEvent(entity, dto);

        assertThat(entity.getPolymarketId()).isEqualTo("16183");
        assertThat(entity.getTitle()).isEqualTo("Kraken IPO?");
        assertThat(entity.getActive()).isTrue();
        assertThat(entity.getClosed()).isFalse();
        assertThat(entity.getVolume()).isEqualByComparingTo("1640541.19");
        assertThat(entity.getEndDate()).isEqualTo(OffsetDateTime.parse("2028-01-01T04:59:00Z"));
        assertThat(entity.getTags()).isEqualTo("Crypto,IPO");
    }

    @Test
    void updateMarketDerivesYesAndNoPrices() {
        PolymarketMarketDTO dto = new PolymarketMarketDTO();
        dto.setId("516950");
        dto.setQuestion("Kraken IPO in 2025?");
        dto.setOutcomes("[\"Yes\", \"No\"]");
        dto.setOutcomePrices("[\"0.42\", \"0.58\"]");

        PolymarketMarket entity = new PolymarketMarket();
        mapper.updateMarket(entity, dto, "16183");

        assertThat(entity.getPolymarketId()).isEqualTo("516950");
        assertThat(entity.getEventPolymarketId()).isEqualTo("16183");
        assertThat(entity.getYesPrice()).isEqualByComparingTo("0.42");
        assertThat(entity.getNoPrice()).isEqualByComparingTo("0.58");
    }

    @Test
    void updateMarketKeepsExistingEventIdWhenNoneProvided() {
        PolymarketMarket entity = new PolymarketMarket();
        entity.setEventPolymarketId("16183");
        PolymarketMarketDTO dto = new PolymarketMarketDTO();
        dto.setId("516950");

        mapper.updateMarket(entity, dto, null);

        assertThat(entity.getEventPolymarketId()).isEqualTo("16183");
    }

    @Test
    void outcomePriceReturnsNullForNonBinaryOrMalformedOutcomes() {
        PolymarketMarketDTO dto = new PolymarketMarketDTO();
        dto.setOutcomes("[\"Trump\", \"Harris\"]");
        dto.setOutcomePrices("[\"0.6\", \"0.4\"]");
        assertThat(mapper.outcomePrice(dto, "Yes")).isNull();
        assertThat(mapper.outcomePrice(dto, "Trump")).isEqualByComparingTo("0.6");

        dto.setOutcomes("not json");
        assertThat(mapper.outcomePrice(dto, "Yes")).isNull();
    }

    @Test
    void parseJsonArrayHandlesNullBlankAndInvalidInput() {
        assertThat(mapper.parseJsonArray(null)).isEmpty();
        assertThat(mapper.parseJsonArray(" ")).isEmpty();
        assertThat(mapper.parseJsonArray("{")).isEmpty();
        assertThat(mapper.parseJsonArray("[\"a\",\"b\"]")).containsExactly("a", "b");
    }
}
