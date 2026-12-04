package com.pheme.provider.polymarket.service;

import com.pheme.entity.PolymarketEvent;
import com.pheme.entity.PolymarketMarket;
import com.pheme.provider.polymarket.client.PolymarketClient;
import com.pheme.provider.polymarket.dto.PolymarketEventDTO;
import com.pheme.provider.polymarket.dto.PolymarketIngestionResult;
import com.pheme.provider.polymarket.dto.PolymarketMarketDTO;
import com.pheme.provider.polymarket.mapper.PolymarketMapper;
import com.pheme.provider.polymarket.repository.PolymarketEventRepository;
import com.pheme.provider.polymarket.repository.PolymarketMarketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class PolymarketIngestionService {

    private static final Logger log = LoggerFactory.getLogger(PolymarketIngestionService.class);

    private final PolymarketClient polymarketClient;
    private final PolymarketEventRepository eventRepository;
    private final PolymarketMarketRepository marketRepository;
    private final PolymarketMapper mapper;
    private final int pageSize;
    private final int maxPages;

    public PolymarketIngestionService(PolymarketClient polymarketClient,
                                      PolymarketEventRepository eventRepository,
                                      PolymarketMarketRepository marketRepository,
                                      PolymarketMapper mapper,
                                      @Value("${polymarket.ingestion.page-size:100}") int pageSize,
                                      @Value("${polymarket.ingestion.max-pages:10}") int maxPages) {
        this.polymarketClient = polymarketClient;
        this.eventRepository = eventRepository;
        this.marketRepository = marketRepository;
        this.mapper = mapper;
        this.pageSize = pageSize;
        this.maxPages = maxPages;
    }

    public PolymarketIngestionResult ingest() {
        log.info("Starting Polymarket ingestion");
        int eventCount = 0;
        int marketCount = 0;
        Set<String> seenEventIds = new HashSet<>();
        boolean fetchedAllOpenEvents = false;

        try {
            for (int page = 0; page < maxPages; page++) {
                List<PolymarketEventDTO> events = polymarketClient.getEvents(pageSize, page * pageSize, true, false);
                if (events == null || events.isEmpty()) {
                    fetchedAllOpenEvents = true;
                    break;
                }

                for (PolymarketEventDTO dto : events) {
                    saveEvent(dto);
                    seenEventIds.add(dto.getId());
                    eventCount++;
                    if (dto.getMarkets() != null) {
                        for (PolymarketMarketDTO marketDto : dto.getMarkets()) {
                            saveMarket(marketDto, dto.getId());
                            marketCount++;
                        }
                    }
                }

                if (events.size() < pageSize) {
                    fetchedAllOpenEvents = true;
                    break;
                }
            }

            refreshEventsNoLongerOpen(seenEventIds, fetchedAllOpenEvents);
            log.info("Polymarket ingestion completed: {} events, {} markets", eventCount, marketCount);
        } catch (Exception ex) {
            log.error("Polymarket ingestion failed", ex);
        }

        return new PolymarketIngestionResult(eventCount, marketCount);
    }

    public PolymarketEvent ingestEvent(String polymarketId) {
        PolymarketEventDTO dto = polymarketClient.getEvent(polymarketId);
        if (dto == null) {
            return null;
        }
        PolymarketEvent event = saveEvent(dto);
        if (dto.getMarkets() != null) {
            for (PolymarketMarketDTO marketDto : dto.getMarkets()) {
                saveMarket(marketDto, dto.getId());
            }
        }
        return event;
    }

    public PolymarketMarket ingestMarket(String polymarketId) {
        PolymarketMarketDTO dto = polymarketClient.getMarket(polymarketId);
        if (dto == null) {
            return null;
        }
        return saveMarket(dto, null);
    }

    private void refreshEventsNoLongerOpen(Set<String> openEventIds, boolean fetchedAllOpenEvents) {
        OffsetDateTime now = OffsetDateTime.now();
        for (PolymarketEvent stored : eventRepository.findByClosedFalse()) {
            boolean mayHaveClosed = fetchedAllOpenEvents
                    || (stored.getEndDate() != null && !stored.getEndDate().isAfter(now));
            if (mayHaveClosed && !openEventIds.contains(stored.getPolymarketId())) {
                ingestEvent(stored.getPolymarketId());
            }
        }
    }

    private PolymarketEvent saveEvent(PolymarketEventDTO dto) {
        PolymarketEvent entity = eventRepository.findByPolymarketId(dto.getId())
                .orElseGet(PolymarketEvent::new);

        mapper.updateEvent(entity, dto);
        entity.setUpdatedAt(OffsetDateTime.now());
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(OffsetDateTime.now());
        }

        return eventRepository.save(entity);
    }

    private PolymarketMarket saveMarket(PolymarketMarketDTO dto, String eventPolymarketId) {
        PolymarketMarket entity = marketRepository.findByPolymarketId(dto.getId())
                .orElseGet(PolymarketMarket::new);

        mapper.updateMarket(entity, dto, eventPolymarketId);
        entity.setUpdatedAt(OffsetDateTime.now());
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(OffsetDateTime.now());
        }

        return marketRepository.save(entity);
    }
}
