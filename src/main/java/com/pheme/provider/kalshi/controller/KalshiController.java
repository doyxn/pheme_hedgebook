package com.pheme.provider.kalshi.controller;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.provider.kalshi.repository.KalshiEventRepository;
import com.pheme.provider.kalshi.repository.KalshiMarketRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/kalshi")
public class KalshiController {

    private final KalshiEventRepository eventRepository;
    private final KalshiMarketRepository marketRepository;

    public KalshiController(KalshiEventRepository eventRepository,
                           KalshiMarketRepository marketRepository) {
        this.eventRepository = eventRepository;
        this.marketRepository = marketRepository;
    }

    @GetMapping("/events")
    public List<KalshiEvent> getEvents() {
        return eventRepository.findAll();
    }

    @GetMapping("/markets")
    public List<KalshiMarket> getMarkets() {
        return marketRepository.findAll();
    }
}
