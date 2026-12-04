package com.pheme.provider.kalshi.mapper;

import com.pheme.entity.KalshiEvent;
import com.pheme.provider.kalshi.dto.KalshiEventResponse;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public void updateEvent(KalshiEvent entity, KalshiEventResponse dto) {
        entity.setEventTicker(dto.getEventTicker());
        entity.setSeriesTicker(dto.getSeriesTicker());
        entity.setTitle(dto.getTitle());
        entity.setSubTitle(dto.getSubTitle());
        entity.setCategory(dto.getCategory());
        entity.setMutuallyExclusive(dto.getMutuallyExclusive());
        entity.setStrikeDate(dto.getStrikeDate());
        entity.setStrikePeriod(dto.getStrikePeriod());
        entity.setLastUpdatedTs(dto.getLastUpdatedTs());
    }
}
