package com.pheme.provider.polymarket.service;

import com.pheme.entity.PolymarketEvent;
import com.pheme.entity.PolymarketMarket;
import com.pheme.provider.polymarket.repository.PolymarketEventRepository;
import com.pheme.provider.polymarket.repository.PolymarketMarketRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PolymarketService {

    private final PolymarketEventRepository eventRepository;
    private final PolymarketMarketRepository marketRepository;

    public PolymarketService(PolymarketEventRepository eventRepository,
                             PolymarketMarketRepository marketRepository) {
        this.eventRepository = eventRepository;
        this.marketRepository = marketRepository;
    }

    public List<PolymarketEvent> getEvents() {
        return eventRepository.findAll();
    }

    public Optional<PolymarketEvent> getEvent(String polymarketId) {
        return eventRepository.findByPolymarketId(polymarketId);
    }

    public Optional<PolymarketEvent> getEventBySlug(String slug) {
        return eventRepository.findBySlug(slug);
    }

    public List<PolymarketMarket> getMarkets() {
        return marketRepository.findAll();
    }

    public Optional<PolymarketMarket> getMarket(String polymarketId) {
        return marketRepository.findByPolymarketId(polymarketId);
    }

    public Optional<PolymarketMarket> getMarketBySlug(String slug) {
        return marketRepository.findBySlug(slug);
    }

    public List<PolymarketMarket> getMarketsForEvent(String eventPolymarketId) {
        return marketRepository.findByEventPolymarketId(eventPolymarketId);
    }
}
