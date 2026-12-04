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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KalshiIngestionServiceTest {

    private static final int PAGE_SIZE = 2;
    private static final int MAX_PAGES = 3;

    @Mock
    private KalshiClient kalshiClient;

    @Mock
    private KalshiEventRepository eventRepository;

    @Mock
    private KalshiMarketRepository marketRepository;

    @Spy
    private EventMapper eventMapper = new EventMapper();

    @Spy
    private MarketMapper marketMapper = new MarketMapper();

    private KalshiIngestionService ingestionService;

    @BeforeEach
    void setUp() {
        ingestionService = new KalshiIngestionService(
                kalshiClient, eventRepository, marketRepository, eventMapper, marketMapper, PAGE_SIZE, MAX_PAGES);
        lenient().when(eventRepository.findByEventTicker(anyString())).thenReturn(Optional.empty());
        lenient().when(marketRepository.findByTicker(anyString())).thenReturn(Optional.empty());
        lenient().when(eventRepository.save(any(KalshiEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(marketRepository.save(any(KalshiMarket.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void ingestFollowsCursorAndSavesEventsWithNestedMarkets() {
        when(kalshiClient.getEvents(PAGE_SIZE, null, "open", true))
                .thenReturn(eventsPage("c1", event("E1", market("M1", "E1"), market("M2", "E1")), event("E2")));
        when(kalshiClient.getEvents(PAGE_SIZE, "c1", "open", true))
                .thenReturn(eventsPage("", event("E3", market("M3", "E3"))));

        KalshiIngestionResult result = ingestionService.ingest();

        assertThat(result).isEqualTo(new KalshiIngestionResult(3, 3));
        verify(eventRepository, times(3)).save(any(KalshiEvent.class));
        ArgumentCaptor<KalshiMarket> captor = ArgumentCaptor.forClass(KalshiMarket.class);
        verify(marketRepository, times(3)).save(captor.capture());
        KalshiMarket first = captor.getAllValues().get(0);
        assertThat(first.getTicker()).isEqualTo("M1");
        assertThat(first.getEvent().getEventTicker()).isEqualTo("E1");
        assertThat(first.getYesBid()).isEqualByComparingTo("0.4200");
        assertThat(first.getVolume()).isEqualByComparingTo("1234.50");
        verify(marketRepository).findByStatusNotIn(KalshiIngestionService.FINAL_MARKET_STATUSES);
    }

    @Test
    void ingestStoppedAtMaxPagesOnlyRefreshesMarketsPastCloseTime() {
        when(kalshiClient.getEvents(anyInt(), any(), anyString(), anyBoolean()))
                .thenReturn(eventsPage("next", event("E1")));
        KalshiMarket pastClose = new KalshiMarket();
        pastClose.setTicker("PAST");
        pastClose.setStatus("active");
        pastClose.setCloseTime(OffsetDateTime.now().minusHours(1));
        KalshiMarket futureClose = new KalshiMarket();
        futureClose.setTicker("FUTURE");
        futureClose.setStatus("active");
        futureClose.setCloseTime(OffsetDateTime.now().plusDays(1));
        when(marketRepository.findByStatusNotIn(KalshiIngestionService.FINAL_MARKET_STATUSES))
                .thenReturn(List.of(pastClose, futureClose));
        when(kalshiClient.getMarketsByTickers(List.of("PAST"))).thenReturn(new GetMarketsResponse());

        KalshiIngestionResult result = ingestionService.ingest();

        assertThat(result.eventsIngested()).isEqualTo(MAX_PAGES);
        verify(kalshiClient, times(MAX_PAGES)).getEvents(anyInt(), any(), anyString(), anyBoolean());
        verify(kalshiClient).getMarketsByTickers(List.of("PAST"));
    }

    @Test
    void ingestKeepsRefreshingClosedMarketsUntilFinalized() {
        KalshiMarket determined = new KalshiMarket();
        determined.setTicker("DET");
        determined.setStatus("determined");
        when(kalshiClient.getEvents(PAGE_SIZE, null, "open", true)).thenReturn(eventsPage(null));
        when(marketRepository.findByStatusNotIn(KalshiIngestionService.FINAL_MARKET_STATUSES))
                .thenReturn(List.of(determined));
        when(marketRepository.findByTicker("DET")).thenReturn(Optional.of(determined));
        KalshiMarketResponse finalized = market("DET", "E0");
        finalized.setStatus("finalized");
        GetMarketsResponse refreshed = new GetMarketsResponse();
        refreshed.setMarkets(List.of(finalized));
        when(kalshiClient.getMarketsByTickers(List.of("DET"))).thenReturn(refreshed);

        ingestionService.ingest();

        assertThat(determined.getStatus()).isEqualTo("finalized");
        verify(marketRepository).save(determined);
    }

    @Test
    void ingestHandlesNullAndEmptyResponses() {
        when(kalshiClient.getEvents(PAGE_SIZE, null, "open", true)).thenReturn(null);

        assertThat(ingestionService.ingest()).isEqualTo(new KalshiIngestionResult(0, 0));
        verify(eventRepository, never()).save(any());
    }

    @Test
    void ingestSwallowsClientErrorsAndReturnsPartialCounts() {
        when(kalshiClient.getEvents(PAGE_SIZE, null, "open", true)).thenReturn(eventsPage("c1", event("E1")));
        when(kalshiClient.getEvents(PAGE_SIZE, "c1", "open", true)).thenThrow(new RuntimeException("boom"));

        assertThat(ingestionService.ingest()).isEqualTo(new KalshiIngestionResult(1, 0));
    }

    @Test
    void ingestRefreshesStoredOpenMarketsMissingFromListing() {
        KalshiMarket seen = new KalshiMarket();
        seen.setTicker("M1");
        KalshiMarket stale = new KalshiMarket();
        stale.setTicker("OLD");
        stale.setStatus("active");
        when(kalshiClient.getEvents(PAGE_SIZE, null, "open", true))
                .thenReturn(eventsPage(null, event("E1", market("M1", "E1"))));
        when(marketRepository.findByStatusNotIn(KalshiIngestionService.FINAL_MARKET_STATUSES)).thenReturn(List.of(seen, stale));
        when(marketRepository.findByTicker("OLD")).thenReturn(Optional.of(stale));
        KalshiMarketResponse closed = market("OLD", "E0");
        closed.setStatus("finalized");
        closed.setResult("yes");
        GetMarketsResponse refreshed = new GetMarketsResponse();
        refreshed.setMarkets(List.of(closed));
        when(kalshiClient.getMarketsByTickers(List.of("OLD"))).thenReturn(refreshed);

        ingestionService.ingest();

        assertThat(stale.getStatus()).isEqualTo("finalized");
        assertThat(stale.getResult()).isEqualTo("yes");
        verify(marketRepository).save(stale);
    }

    @Test
    void ingestUpdatesExistingEventInsteadOfCreatingDuplicate() {
        OffsetDateTime createdAt = OffsetDateTime.parse("2024-01-01T00:00:00Z");
        KalshiEvent existing = new KalshiEvent();
        existing.setId(7L);
        existing.setEventTicker("E1");
        existing.setCreatedAt(createdAt);
        when(eventRepository.findByEventTicker("E1")).thenReturn(Optional.of(existing));
        when(kalshiClient.getEvents(PAGE_SIZE, null, "open", true)).thenReturn(eventsPage(null, event("E1")));

        ingestionService.ingest();

        verify(eventRepository).save(existing);
        assertThat(existing.getId()).isEqualTo(7L);
        assertThat(existing.getTitle()).isEqualTo("Event E1");
        assertThat(existing.getCreatedAt()).isEqualTo(createdAt);
        assertThat(existing.getUpdatedAt()).isNotNull();
    }

    @Test
    void ingestEventSavesEventAndSiblingMarkets() {
        GetEventResponse response = new GetEventResponse();
        response.setEvent(event("E1"));
        response.setMarkets(List.of(market("M1", "E1")));
        when(kalshiClient.getEvent("E1")).thenReturn(response);

        KalshiEvent event = ingestionService.ingestEvent("E1");

        assertThat(event.getEventTicker()).isEqualTo("E1");
        ArgumentCaptor<KalshiMarket> captor = ArgumentCaptor.forClass(KalshiMarket.class);
        verify(marketRepository).save(captor.capture());
        assertThat(captor.getValue().getEvent()).isSameAs(event);
    }

    @Test
    void ingestEventReturnsNullWhenNotFound() {
        when(kalshiClient.getEvent("missing")).thenReturn(null);

        assertThat(ingestionService.ingestEvent("missing")).isNull();
        verifyNoInteractions(eventRepository, marketRepository);
    }

    @Test
    void ingestMarketSavesMarketLinkedToStoredEvent() {
        KalshiEvent stored = new KalshiEvent();
        stored.setEventTicker("E1");
        when(eventRepository.findByEventTicker("E1")).thenReturn(Optional.of(stored));
        GetMarketResponse response = new GetMarketResponse();
        response.setMarket(market("M1", "E1"));
        when(kalshiClient.getMarket("M1")).thenReturn(response);

        KalshiMarket market = ingestionService.ingestMarket("M1");

        assertThat(market.getTicker()).isEqualTo("M1");
        assertThat(market.getEvent()).isSameAs(stored);
        assertThat(market.getStatus()).isEqualTo("active");
    }

    @Test
    void ingestMarketReturnsNullWhenNotFound() {
        when(kalshiClient.getMarket("missing")).thenReturn(null);

        assertThat(ingestionService.ingestMarket("missing")).isNull();
        verifyNoInteractions(marketRepository);
    }

    @Test
    void ingestRefreshFallsBackToHistoricalMarketsForArchivedTickers() {
        KalshiMarket archived = new KalshiMarket();
        archived.setTicker("ARCH");
        archived.setStatus("determined");
        when(kalshiClient.getEvents(PAGE_SIZE, null, "open", true)).thenReturn(eventsPage(null));
        when(marketRepository.findByStatusNotIn(KalshiIngestionService.FINAL_MARKET_STATUSES))
                .thenReturn(List.of(archived));
        when(marketRepository.findByTicker("ARCH")).thenReturn(Optional.of(archived));
        when(kalshiClient.getMarketsByTickers(List.of("ARCH"))).thenReturn(new GetMarketsResponse());
        KalshiMarketResponse finalized = market("ARCH", "E0");
        finalized.setStatus("finalized");
        GetMarketsResponse historical = new GetMarketsResponse();
        historical.setMarkets(List.of(finalized));
        when(kalshiClient.getHistoricalMarketsByTickers(List.of("ARCH"))).thenReturn(historical);

        ingestionService.ingest();

        assertThat(archived.getStatus()).isEqualTo("finalized");
        verify(marketRepository).save(archived);
    }

    private static GetEventsResponse eventsPage(String cursor, KalshiEventResponse... events) {
        GetEventsResponse response = new GetEventsResponse();
        response.setCursor(cursor);
        response.setEvents(List.of(events));
        return response;
    }

    private static KalshiEventResponse event(String ticker, KalshiMarketResponse... markets) {
        KalshiEventResponse dto = new KalshiEventResponse();
        dto.setEventTicker(ticker);
        dto.setTitle("Event " + ticker);
        dto.setMarkets(List.of(markets));
        return dto;
    }

    private static KalshiMarketResponse market(String ticker, String eventTicker) {
        KalshiMarketResponse dto = new KalshiMarketResponse();
        dto.setTicker(ticker);
        dto.setEventTicker(eventTicker);
        dto.setTitle("Market " + ticker);
        dto.setStatus("active");
        dto.setYesBidDollars("0.4200");
        dto.setVolumeFp("1234.50");
        return dto;
    }
}
