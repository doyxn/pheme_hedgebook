package com.pheme.provider.kalshi.controller;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.provider.kalshi.dto.KalshiIngestionResult;
import com.pheme.provider.kalshi.service.KalshiIngestionService;
import com.pheme.provider.kalshi.service.KalshiMarketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/kalshi")
public class KalshiController {

    private final KalshiMarketService marketService;
    private final KalshiIngestionService ingestionService;

    public KalshiController(KalshiMarketService marketService,
                            KalshiIngestionService ingestionService) {
        this.marketService = marketService;
        this.ingestionService = ingestionService;
    }

    @GetMapping("/events")
    public List<KalshiEvent> getEvents(@RequestParam(name = "series_ticker", required = false) String seriesTicker) {
        return marketService.getEvents(seriesTicker);
    }

    @GetMapping("/events/{eventTicker}")
    public ResponseEntity<KalshiEvent> getEvent(@PathVariable String eventTicker) {
        return ResponseEntity.of(marketService.getEvent(eventTicker));
    }

    @GetMapping("/events/{eventTicker}/markets")
    public List<KalshiMarket> getMarketsForEvent(@PathVariable String eventTicker) {
        return marketService.getMarketsForEvent(eventTicker);
    }

    @GetMapping("/markets")
    public List<KalshiMarket> getMarkets(@RequestParam(required = false) String status) {
        return marketService.getMarkets(status);
    }

    @GetMapping("/markets/{ticker}")
    public ResponseEntity<KalshiMarket> getMarket(@PathVariable String ticker) {
        return ResponseEntity.of(marketService.getMarket(ticker));
    }

    @PostMapping("/ingest")
    public KalshiIngestionResult ingest() {
        return ingestionService.ingest();
    }

    @PostMapping("/events/{eventTicker}/ingest")
    public ResponseEntity<KalshiEvent> ingestEvent(@PathVariable String eventTicker) {
        KalshiEvent event = ingestionService.ingestEvent(eventTicker);
        return event == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(event);
    }

    @PostMapping("/markets/{ticker}/ingest")
    public ResponseEntity<KalshiMarket> ingestMarket(@PathVariable String ticker) {
        KalshiMarket market = ingestionService.ingestMarket(ticker);
        return market == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(market);
    }
}
