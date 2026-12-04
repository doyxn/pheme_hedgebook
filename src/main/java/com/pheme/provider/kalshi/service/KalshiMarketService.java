package com.pheme.provider.kalshi.service;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.provider.kalshi.repository.KalshiEventRepository;
import com.pheme.provider.kalshi.repository.KalshiMarketRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class KalshiMarketService {

    private final KalshiEventRepository eventRepository;
    private final KalshiMarketRepository marketRepository;

    public KalshiMarketService(KalshiEventRepository eventRepository,
                               KalshiMarketRepository marketRepository) {
        this.eventRepository = eventRepository;
        this.marketRepository = marketRepository;
    }

    public List<KalshiEvent> getEvents(String seriesTicker) {
        return seriesTicker == null ? eventRepository.findAll() : eventRepository.findBySeriesTicker(seriesTicker);
    }

    public Optional<KalshiEvent> getEvent(String eventTicker) {
        return eventRepository.findByEventTicker(eventTicker);
    }

    public List<KalshiMarket> getMarkets(String status) {
        return status == null ? marketRepository.findAll() : marketRepository.findByStatus(status);
    }

    public Optional<KalshiMarket> getMarket(String ticker) {
        return marketRepository.findByTicker(ticker);
    }

    public List<KalshiMarket> getMarketsForEvent(String eventTicker) {
        return marketRepository.findByEventTicker(eventTicker);
    }
}
