package com.pheme.provider.polymarket.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pheme.entity.PolymarketEvent;
import com.pheme.entity.PolymarketMarket;
import com.pheme.provider.polymarket.dto.PolymarketEventDTO;
import com.pheme.provider.polymarket.dto.PolymarketMarketDTO;
import com.pheme.provider.polymarket.dto.PolymarketTagDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class PolymarketMapper {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {};

    public void updateEvent(PolymarketEvent entity, PolymarketEventDTO dto) {
        entity.setPolymarketId(dto.getId());
        entity.setTicker(dto.getTicker());
        entity.setSlug(dto.getSlug());
        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setCategory(dto.getCategory());
        entity.setTags(joinTagLabels(dto.getTags()));
        entity.setActive(dto.getActive());
        entity.setClosed(dto.getClosed());
        entity.setLiquidity(dto.getLiquidity());
        entity.setVolume(dto.getVolume());
        entity.setOpenInterest(dto.getOpenInterest());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
    }

    public void updateMarket(PolymarketMarket entity, PolymarketMarketDTO dto, String eventPolymarketId) {
        entity.setPolymarketId(dto.getId());
        if (eventPolymarketId != null) {
            entity.setEventPolymarketId(eventPolymarketId);
        }
        entity.setConditionId(dto.getConditionId());
        entity.setSlug(dto.getSlug());
        entity.setQuestion(dto.getQuestion());
        entity.setDescription(dto.getDescription());
        entity.setOutcomes(dto.getOutcomes());
        entity.setOutcomePrices(dto.getOutcomePrices());
        entity.setYesPrice(outcomePrice(dto, "Yes"));
        entity.setNoPrice(outcomePrice(dto, "No"));
        entity.setLastTradePrice(dto.getLastTradePrice());
        entity.setBestBid(dto.getBestBid());
        entity.setBestAsk(dto.getBestAsk());
        entity.setVolume(dto.getVolume());
        entity.setLiquidity(dto.getLiquidity());
        entity.setActive(dto.getActive());
        entity.setClosed(dto.getClosed());
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
    }

    public BigDecimal outcomePrice(PolymarketMarketDTO dto, String outcome) {
        List<String> outcomes = parseJsonArray(dto.getOutcomes());
        List<String> prices = parseJsonArray(dto.getOutcomePrices());
        for (int i = 0; i < outcomes.size() && i < prices.size(); i++) {
            if (outcome.equalsIgnoreCase(outcomes.get(i))) {
                try {
                    return new BigDecimal(prices.get(i));
                } catch (NumberFormatException ex) {
                    return null;
                }
            }
        }
        return null;
    }

    public List<String> parseJsonArray(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(json, STRING_LIST);
        } catch (Exception ex) {
            return Collections.emptyList();
        }
    }

    private String joinTagLabels(List<PolymarketTagDTO> tags) {
        if (tags == null || tags.isEmpty()) {
            return null;
        }
        return tags.stream()
                .map(PolymarketTagDTO::getLabel)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(","));
    }
}
