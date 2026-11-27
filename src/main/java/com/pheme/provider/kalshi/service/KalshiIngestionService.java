package com.pheme.provider.kalshi.service;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.provider.kalshi.client.KalshiClient;
import com.pheme.provider.kalshi.dto.KalshiEventDTO;
import com.pheme.provider.kalshi.dto.KalshiEventsResponse;
import com.pheme.provider.kalshi.dto.KalshiMarketDTO;
import com.pheme.provider.kalshi.dto.KalshiMarketsResponse;
import com.pheme.provider.kalshi.repository.KalshiEventRepository;
import com.pheme.provider.kalshi.repository.KalshiMarketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class KalshiIngestionService {

    private static final Logger log = LoggerFactory.getLogger(KalshiIngestionService.class);

    private final KalshiClient kalshiClient;
    private final KalshiEventRepository eventRepository;
    private final KalshiMarketRepository marketRepository;

    public KalshiIngestionService(KalshiClient kalshiClient,
                                  KalshiEventRepository eventRepository,
                                  KalshiMarketRepository marketRepository) {
        this.kalshiClient = kalshiClient;
        this.eventRepository = eventRepository;
        this.marketRepository = marketRepository;
    }

    public void ingest() {
        log.info("Starting Kalshi ingestion");

        try {
            KalshiEventsResponse eventsResponse = kalshiClient.getEvents();
            List<KalshiEventDTO> eventDtos = eventsResponse.getEvents();
            log.info("Retrieved {} events", eventDtos == null ? 0 : eventDtos.size());

            if (eventDtos != null) {
                for (KalshiEventDTO dto : eventDtos) {
                    saveEvent(dto);
                }
            }

            KalshiMarketsResponse marketsResponse = kalshiClient.getMarkets();
            List<KalshiMarketDTO> marketDtos = marketsResponse.getMarkets();
            log.info("Retrieved {} markets", marketDtos == null ? 0 : marketDtos.size());

            if (marketDtos != null) {
                for (KalshiMarketDTO dto : marketDtos) {
                    saveMarket(dto);
                }
            }

            log.info("Kalshi ingestion completed");
        } catch (Exception ex) {
            log.error("Kalshi ingestion failed", ex);
        }
    }

    private void saveEvent(KalshiEventDTO dto) {
        KalshiEvent entity = eventRepository.findByEventTicker(dto.getEventTicker())
                .orElseGet(KalshiEvent::new);

        entity.setEventTicker(dto.getEventTicker());
        entity.setTitle(dto.getTitle());
        entity.setCategory(dto.getCategory());
        entity.setStatus(dto.getStatus());
        entity.setCloseTime(dto.getCloseTime());
        entity.setUpdatedAt(OffsetDateTime.now());

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(OffsetDateTime.now());
        }

        eventRepository.save(entity);
    }

    private void saveMarket(KalshiMarketDTO dto) {
        KalshiMarket entity = marketRepository.findByTicker(dto.getTicker())
                .orElseGet(KalshiMarket::new);

        entity.setTicker(dto.getTicker());
        entity.setEventTicker(dto.getEventTicker());
        entity.setTitle(dto.getTitle());
        entity.setSubtitle(dto.getSubtitle());
        entity.setYesPrice(dto.getYesPrice());
        entity.setNoPrice(dto.getNoPrice());
        entity.setVolume(dto.getVolume());
        entity.setStatus(dto.getStatus());
        entity.setCloseTime(dto.getCloseTime());
        entity.setUpdatedAt(OffsetDateTime.now());

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(OffsetDateTime.now());
        }

        marketRepository.save(entity);
    }
}
