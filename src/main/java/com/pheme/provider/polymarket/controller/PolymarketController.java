package com.pheme.provider.polymarket.controller;

import com.pheme.entity.PolymarketEvent;
import com.pheme.entity.PolymarketMarket;
import com.pheme.provider.polymarket.dto.PolymarketIngestionResult;
import com.pheme.provider.polymarket.service.PolymarketIngestionService;
import com.pheme.provider.polymarket.service.PolymarketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/polymarket")
public class PolymarketController {

    private final PolymarketService polymarketService;
    private final PolymarketIngestionService ingestionService;

    public PolymarketController(PolymarketService polymarketService,
                                PolymarketIngestionService ingestionService) {
        this.polymarketService = polymarketService;
        this.ingestionService = ingestionService;
    }

    @GetMapping("/events")
    public List<PolymarketEvent> getEvents() {
        return polymarketService.getEvents();
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<PolymarketEvent> getEvent(@PathVariable String id) {
        return ResponseEntity.of(polymarketService.getEvent(id));
    }

    @GetMapping("/events/slug/{slug}")
    public ResponseEntity<PolymarketEvent> getEventBySlug(@PathVariable String slug) {
        return ResponseEntity.of(polymarketService.getEventBySlug(slug));
    }

    @GetMapping("/events/{id}/markets")
    public List<PolymarketMarket> getMarketsForEvent(@PathVariable String id) {
        return polymarketService.getMarketsForEvent(id);
    }

    @GetMapping("/markets")
    public List<PolymarketMarket> getMarkets() {
        return polymarketService.getMarkets();
    }

    @GetMapping("/markets/{id}")
    public ResponseEntity<PolymarketMarket> getMarket(@PathVariable String id) {
        return ResponseEntity.of(polymarketService.getMarket(id));
    }

    @GetMapping("/markets/slug/{slug}")
    public ResponseEntity<PolymarketMarket> getMarketBySlug(@PathVariable String slug) {
        return ResponseEntity.of(polymarketService.getMarketBySlug(slug));
    }

    @PostMapping("/ingest")
    public PolymarketIngestionResult ingest() {
        return ingestionService.ingest();
    }

    @PostMapping("/events/{id}/ingest")
    public ResponseEntity<PolymarketEvent> ingestEvent(@PathVariable String id) {
        PolymarketEvent event = ingestionService.ingestEvent(id);
        return event == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(event);
    }

    @PostMapping("/markets/{id}/ingest")
    public ResponseEntity<PolymarketMarket> ingestMarket(@PathVariable String id) {
        PolymarketMarket market = ingestionService.ingestMarket(id);
        return market == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(market);
    }
}
