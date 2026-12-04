package com.pheme.provider.kalshi.service;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.provider.kalshi.client.KalshiClient;
import com.pheme.provider.kalshi.dto.GetEventResponse;
import com.pheme.provider.kalshi.dto.GetEventsResponse;
import com.pheme.provider.kalshi.dto.GetMarketResponse;
import com.pheme.provider.kalshi.dto.GetMarketsResponse;
import com.pheme.provider.kalshi.dto.KalshiEventResponse;
import com.pheme.provider.kalshi.dto.KalshiIngestionResult;
import com.pheme.provider.kalshi.dto.KalshiMarketResponse;
import com.pheme.provider.kalshi.mapper.EventMapper;
import com.pheme.provider.kalshi.mapper.MarketMapper;
import com.pheme.provider.kalshi.repository.KalshiEventRepository;
import com.pheme.provider.kalshi.repository.KalshiMarketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class KalshiIngestionService {

    private static final Logger log = LoggerFactory.getLogger(KalshiIngestionService.class);

    static final String OPEN_EVENT_STATUS = "open";
    static final List<String> FINAL_MARKET_STATUSES = List.of("finalized");
    static final int REFRESH_BATCH_SIZE = 100;

    private final KalshiClient kalshiClient;
    private final KalshiEventRepository eventRepository;
    private final KalshiMarketRepository marketRepository;
    private final EventMapper eventMapper;
    private final MarketMapper marketMapper;
    private final int pageSize;
    private final int maxPages;

    public KalshiIngestionService(KalshiClient kalshiClient,
                                  KalshiEventRepository eventRepository,
                                  KalshiMarketRepository marketRepository,
                                  EventMapper eventMapper,
                                  MarketMapper marketMapper,
                                  @Value("${kalshi.ingestion.page-size:200}") int pageSize,
                                  @Value("${kalshi.ingestion.max-pages:10}") int maxPages) {
        this.kalshiClient = kalshiClient;
        this.eventRepository = eventRepository;
        this.marketRepository = marketRepository;
        this.eventMapper = eventMapper;
        this.marketMapper = marketMapper;
        this.pageSize = pageSize;
        this.maxPages = maxPages;
    }

    public KalshiIngestionResult ingest() {
        log.info("Starting Kalshi ingestion");
        int eventCount = 0;
        int marketCount = 0;
        Set<String> seenMarketTickers = new HashSet<>();
        boolean fetchedAllOpenEvents = false;
        String cursor = null;

        try {
            for (int page = 0; page < maxPages; page++) {
                GetEventsResponse response = kalshiClient.getEvents(pageSize, cursor, OPEN_EVENT_STATUS, true);
                List<KalshiEventResponse> events = response == null ? null : response.getEvents();
                if (events == null || events.isEmpty()) {
                    fetchedAllOpenEvents = true;
                    break;
                }

                for (KalshiEventResponse dto : events) {
                    KalshiEvent event = saveEvent(dto);
                    eventCount++;
                    if (dto.getMarkets() != null) {
                        for (KalshiMarketResponse marketDto : dto.getMarkets()) {
                            saveMarket(marketDto, event);
                            seenMarketTickers.add(marketDto.getTicker());
                            marketCount++;
                        }
                    }
                }

                cursor = response.getCursor();
                if (cursor == null || cursor.isBlank()) {
                    fetchedAllOpenEvents = true;
                    break;
                }
            }

            refreshUnsettledMarkets(seenMarketTickers, fetchedAllOpenEvents);
            log.info("Kalshi ingestion completed: {} events, {} markets", eventCount, marketCount);
        } catch (Exception ex) {
            log.error("Kalshi ingestion failed", ex);
        }

        return new KalshiIngestionResult(eventCount, marketCount);
    }

    public KalshiEvent ingestEvent(String eventTicker) {
        GetEventResponse response = kalshiClient.getEvent(eventTicker);
        if (response == null || response.getEvent() == null) {
            return null;
        }
        KalshiEvent event = saveEvent(response.getEvent());
        List<KalshiMarketResponse> markets = response.getMarkets() != null
                ? response.getMarkets()
                : response.getEvent().getMarkets();
        if (markets != null) {
            for (KalshiMarketResponse marketDto : markets) {
                saveMarket(marketDto, event);
            }
        }
        return event;
    }

    public KalshiMarket ingestMarket(String ticker) {
        GetMarketResponse response = kalshiClient.getMarket(ticker);
        if (response == null || response.getMarket() == null) {
            return null;
        }
        KalshiMarketResponse dto = response.getMarket();
        KalshiEvent event = eventRepository.findByEventTicker(dto.getEventTicker()).orElse(null);
        return saveMarket(dto, event);
    }

    private void refreshUnsettledMarkets(Set<String> seenMarketTickers, boolean fetchedAllOpenEvents) {
        OffsetDateTime now = OffsetDateTime.now();
        List<String> stale = marketRepository.findByStatusNotIn(FINAL_MARKET_STATUSES).stream()
                .filter(market -> !seenMarketTickers.contains(market.getTicker()))
                .filter(market -> fetchedAllOpenEvents
                        || (market.getCloseTime() != null && !market.getCloseTime().isAfter(now)))
                .map(KalshiMarket::getTicker)
                .toList();

        for (int i = 0; i < stale.size(); i += REFRESH_BATCH_SIZE) {
            List<String> batch = stale.subList(i, Math.min(i + REFRESH_BATCH_SIZE, stale.size()));
            Set<String> found = saveRefreshedMarkets(kalshiClient.getMarketsByTickers(batch));
            List<String> archived = batch.stream().filter(ticker -> !found.contains(ticker)).toList();
            if (!archived.isEmpty()) {
                saveRefreshedMarkets(kalshiClient.getHistoricalMarketsByTickers(archived));
            }
        }
    }

    private Set<String> saveRefreshedMarkets(GetMarketsResponse response) {
        Set<String> saved = new HashSet<>();
        if (response == null || response.getMarkets() == null) {
            return saved;
        }
        for (KalshiMarketResponse dto : response.getMarkets()) {
            KalshiEvent event = eventRepository.findByEventTicker(dto.getEventTicker()).orElse(null);
            saveMarket(dto, event);
            saved.add(dto.getTicker());
        }
        return saved;
    }

    private KalshiEvent saveEvent(KalshiEventResponse dto) {
        KalshiEvent entity = eventRepository.findByEventTicker(dto.getEventTicker())
                .orElseGet(KalshiEvent::new);

        eventMapper.updateEvent(entity, dto);
        entity.setUpdatedAt(OffsetDateTime.now());
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(OffsetDateTime.now());
        }

        return eventRepository.save(entity);
    }

    private KalshiMarket saveMarket(KalshiMarketResponse dto, KalshiEvent event) {
        KalshiMarket entity = marketRepository.findByTicker(dto.getTicker())
                .orElseGet(KalshiMarket::new);

        marketMapper.updateMarket(entity, dto);
        if (event != null) {
            entity.setEvent(event);
        }
        entity.setUpdatedAt(OffsetDateTime.now());
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(OffsetDateTime.now());
        }

        return marketRepository.save(entity);
    }
}
