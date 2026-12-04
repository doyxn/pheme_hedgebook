package com.pheme.services;

import com.pheme.provider.kalshi.dto.KalshiIngestionResult;
import com.pheme.provider.kalshi.service.KalshiIngestionService;
import com.pheme.provider.polymarket.dto.PolymarketIngestionResult;
import com.pheme.provider.polymarket.service.PolymarketIngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class DailySyncService {

    private static final Logger log = LoggerFactory.getLogger(DailySyncService.class);

    private final KalshiIngestionService kalshiIngestionService;
    private final PolymarketIngestionService polymarketIngestionService;

    public DailySyncService(KalshiIngestionService kalshiIngestionService,
                            PolymarketIngestionService polymarketIngestionService) {
        this.kalshiIngestionService = kalshiIngestionService;
        this.polymarketIngestionService = polymarketIngestionService;
    }

    @Scheduled(cron = "${sync.daily.cron:0 0 5 * * *}", zone = "${sync.daily.zone:UTC}")
    public DailySyncResult run() {
        OffsetDateTime startedAt = OffsetDateTime.now();
        log.info("Starting daily sync");

        KalshiIngestionResult kalshi = syncKalshi();
        PolymarketIngestionResult polymarket = syncPolymarket();

        DailySyncResult result = new DailySyncResult(kalshi, polymarket, startedAt, OffsetDateTime.now());
        log.info("Daily sync completed: kalshi={}, polymarket={}", kalshi, polymarket);
        return result;
    }

    private KalshiIngestionResult syncKalshi() {
        try {
            return kalshiIngestionService.ingest();
        } catch (Exception ex) {
            log.error("Daily Kalshi sync failed", ex);
            return null;
        }
    }

    private PolymarketIngestionResult syncPolymarket() {
        try {
            return polymarketIngestionService.ingest();
        } catch (Exception ex) {
            log.error("Daily Polymarket sync failed", ex);
            return null;
        }
    }
}
