package com.pheme.provider.polymarket.scheduler;

import com.pheme.provider.polymarket.service.PolymarketIngestionService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class PolymarketScheduler {

    private final PolymarketIngestionService ingestionService;

    public PolymarketScheduler(PolymarketIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @Scheduled(fixedDelayString = "${polymarket.ingestion.interval:3600000}")
    public void runIngestion() {
        ingestionService.ingest();
    }
}
