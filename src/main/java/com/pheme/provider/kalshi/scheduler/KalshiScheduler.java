package com.pheme.provider.kalshi.scheduler;

import com.pheme.provider.kalshi.service.KalshiIngestionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class KalshiScheduler {

    private final KalshiIngestionService ingestionService;

    public KalshiScheduler(KalshiIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @Scheduled(fixedDelayString = "${kalshi.ingestion.interval:3600000}")
    public void runIngestion() {
        ingestionService.ingest();
    }
}
