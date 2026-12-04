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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolymarketIngestionServiceTest {

    private static final int PAGE_SIZE = 2;
    private static final int MAX_PAGES = 3;

    @Mock
    private PolymarketClient polymarketClient;

    @Mock
    private PolymarketEventRepository eventRepository;

    @Mock
    private PolymarketMarketRepository marketRepository;

    @Spy
    private PolymarketMapper mapper = new PolymarketMapper();

    private PolymarketIngestionService ingestionService;

    @BeforeEach
    void setUp() {
        ingestionService = new PolymarketIngestionService(
                polymarketClient, eventRepository, marketRepository, mapper, PAGE_SIZE, MAX_PAGES);
        lenient().when(eventRepository.findByPolymarketId(anyString())).thenReturn(Optional.empty());
        lenient().when(marketRepository.findByPolymarketId(anyString())).thenReturn(Optional.empty());
        lenient().when(eventRepository.save(any(PolymarketEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(marketRepository.save(any(PolymarketMarket.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void ingestSavesEventsAndNestedMarketsAndStopsOnPartialPage() {
        when(polymarketClient.getEvents(PAGE_SIZE, 0, true, false))
                .thenReturn(List.of(eventDto("e1", marketDto("m1"), marketDto("m2")), eventDto("e2", marketDto("m3"))));
        when(polymarketClient.getEvents(PAGE_SIZE, 2, true, false))
                .thenReturn(List.of(eventDto("e3")));

        PolymarketIngestionResult result = ingestionService.ingest();

        assertThat(result).isEqualTo(new PolymarketIngestionResult(3, 3));
        verify(polymarketClient, times(2)).getEvents(anyInt(), anyInt(), any(Boolean.class), any(Boolean.class));
        verify(eventRepository, times(3)).save(any(PolymarketEvent.class));

        ArgumentCaptor<PolymarketMarket> marketCaptor = ArgumentCaptor.forClass(PolymarketMarket.class);
        verify(marketRepository, times(3)).save(marketCaptor.capture());
        assertThat(marketCaptor.getAllValues())
                .extracting(PolymarketMarket::getPolymarketId, PolymarketMarket::getEventPolymarketId)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple("m1", "e1"),
                        org.assertj.core.groups.Tuple.tuple("m2", "e1"),
                        org.assertj.core.groups.Tuple.tuple("m3", "e2"));
    }

    @Test
    void ingestStopsAtMaxPages() {
        when(polymarketClient.getEvents(anyInt(), anyInt(), any(Boolean.class), any(Boolean.class)))
                .thenAnswer(inv -> List.of(eventDto("a" + inv.getArgument(1)), eventDto("b" + inv.getArgument(1))));

        PolymarketIngestionResult result = ingestionService.ingest();

        assertThat(result.eventsIngested()).isEqualTo(PAGE_SIZE * MAX_PAGES);
        verify(polymarketClient).getEvents(PAGE_SIZE, 0, true, false);
        verify(polymarketClient).getEvents(PAGE_SIZE, 2, true, false);
        verify(polymarketClient).getEvents(PAGE_SIZE, 4, true, false);
        verify(polymarketClient, never()).getEvents(PAGE_SIZE, 6, true, false);
    }

    @Test
    void ingestStoppedAtMaxPagesOnlyRefreshesEventsPastEndDate() {
        when(polymarketClient.getEvents(anyInt(), anyInt(), any(Boolean.class), any(Boolean.class)))
                .thenAnswer(inv -> List.of(eventDto("a" + inv.getArgument(1)), eventDto("b" + inv.getArgument(1))));
        PolymarketEvent ended = new PolymarketEvent();
        ended.setPolymarketId("ended");
        ended.setEndDate(OffsetDateTime.now().minusHours(1));
        PolymarketEvent future = new PolymarketEvent();
        future.setPolymarketId("future");
        future.setEndDate(OffsetDateTime.now().plusDays(1));
        when(eventRepository.findByClosedFalse()).thenReturn(List.of(ended, future));

        ingestionService.ingest();

        verify(polymarketClient).getEvent("ended");
        verify(polymarketClient, never()).getEvent("future");
    }

    @Test
    void ingestRefreshesStoredOpenEventsMissingFromOpenListing() {
        PolymarketEvent stillOpen = new PolymarketEvent();
        stillOpen.setPolymarketId("e1");
        PolymarketEvent nowClosed = new PolymarketEvent();
        nowClosed.setPolymarketId("e9");
        nowClosed.setClosed(false);
        when(polymarketClient.getEvents(PAGE_SIZE, 0, true, false)).thenReturn(List.of(eventDto("e1")));
        when(eventRepository.findByClosedFalse()).thenReturn(List.of(stillOpen, nowClosed));
        when(eventRepository.findByPolymarketId("e9")).thenReturn(Optional.of(nowClosed));
        PolymarketEventDTO closedDto = eventDto("e9", marketDto("m9"));
        closedDto.setClosed(true);
        when(polymarketClient.getEvent("e9")).thenReturn(closedDto);

        PolymarketIngestionResult result = ingestionService.ingest();

        assertThat(result).isEqualTo(new PolymarketIngestionResult(1, 0));
        verify(polymarketClient, never()).getEvent("e1");
        verify(eventRepository).save(nowClosed);
        assertThat(nowClosed.getClosed()).isTrue();
        ArgumentCaptor<PolymarketMarket> marketCaptor = ArgumentCaptor.forClass(PolymarketMarket.class);
        verify(marketRepository).save(marketCaptor.capture());
        assertThat(marketCaptor.getValue().getPolymarketId()).isEqualTo("m9");
    }

    @Test
    void ingestStopsOnEmptyPage() {
        when(polymarketClient.getEvents(PAGE_SIZE, 0, true, false)).thenReturn(Collections.emptyList());

        PolymarketIngestionResult result = ingestionService.ingest();

        assertThat(result).isEqualTo(new PolymarketIngestionResult(0, 0));
        verify(eventRepository, never()).save(any());
        verify(marketRepository, never()).save(any());
    }

    @Test
    void ingestHandlesNullResponse() {
        when(polymarketClient.getEvents(PAGE_SIZE, 0, true, false)).thenReturn(null);

        assertThat(ingestionService.ingest()).isEqualTo(new PolymarketIngestionResult(0, 0));
        verify(eventRepository, never()).save(any());
    }

    @Test
    void ingestSwallowsClientErrorsAndReturnsPartialCounts() {
        when(polymarketClient.getEvents(PAGE_SIZE, 0, true, false))
                .thenReturn(List.of(eventDto("e1"), eventDto("e2")));
        when(polymarketClient.getEvents(PAGE_SIZE, 2, true, false))
                .thenThrow(new RuntimeException("boom"));

        PolymarketIngestionResult result = ingestionService.ingest();

        assertThat(result).isEqualTo(new PolymarketIngestionResult(2, 0));
    }

    @Test
    void ingestUpdatesExistingEntitiesInsteadOfCreatingDuplicates() {
        OffsetDateTime originalCreatedAt = OffsetDateTime.parse("2024-01-01T00:00:00Z");
        PolymarketEvent existingEvent = new PolymarketEvent();
        existingEvent.setId(10L);
        existingEvent.setPolymarketId("e1");
        existingEvent.setTitle("old title");
        existingEvent.setCreatedAt(originalCreatedAt);
        PolymarketMarket existingMarket = new PolymarketMarket();
        existingMarket.setId(20L);
        existingMarket.setPolymarketId("m1");
        existingMarket.setCreatedAt(originalCreatedAt);
        when(eventRepository.findByPolymarketId("e1")).thenReturn(Optional.of(existingEvent));
        when(marketRepository.findByPolymarketId("m1")).thenReturn(Optional.of(existingMarket));
        when(polymarketClient.getEvents(PAGE_SIZE, 0, true, false))
                .thenReturn(List.of(eventDto("e1", marketDto("m1"))));

        ingestionService.ingest();

        verify(eventRepository).save(existingEvent);
        verify(marketRepository).save(existingMarket);
        assertThat(existingEvent.getId()).isEqualTo(10L);
        assertThat(existingEvent.getTitle()).isEqualTo("Event e1");
        assertThat(existingEvent.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(existingEvent.getUpdatedAt()).isNotNull();
        assertThat(existingMarket.getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(existingMarket.getYesPrice()).isEqualByComparingTo("0.35");
    }

    @Test
    void ingestEventSavesEventAndMarkets() {
        when(polymarketClient.getEvent("e1")).thenReturn(eventDto("e1", marketDto("m1")));

        PolymarketEvent event = ingestionService.ingestEvent("e1");

        assertThat(event.getPolymarketId()).isEqualTo("e1");
        assertThat(event.getCreatedAt()).isNotNull();
        ArgumentCaptor<PolymarketMarket> marketCaptor = ArgumentCaptor.forClass(PolymarketMarket.class);
        verify(marketRepository).save(marketCaptor.capture());
        assertThat(marketCaptor.getValue().getEventPolymarketId()).isEqualTo("e1");
    }

    @Test
    void ingestEventReturnsNullWhenClientReturnsNothing() {
        when(polymarketClient.getEvent("missing")).thenReturn(null);

        assertThat(ingestionService.ingestEvent("missing")).isNull();
        verifyNoInteractions(eventRepository, marketRepository);
    }

    @Test
    void ingestMarketSavesMarket() {
        when(polymarketClient.getMarket("m1")).thenReturn(marketDto("m1"));

        PolymarketMarket market = ingestionService.ingestMarket("m1");

        assertThat(market.getPolymarketId()).isEqualTo("m1");
        assertThat(market.getQuestion()).isEqualTo("Market m1?");
        assertThat(market.getEventPolymarketId()).isNull();
        verify(marketRepository).save(market);
    }

    @Test
    void ingestMarketReturnsNullWhenClientReturnsNothing() {
        when(polymarketClient.getMarket("missing")).thenReturn(null);

        assertThat(ingestionService.ingestMarket("missing")).isNull();
        verifyNoInteractions(marketRepository);
    }

    private static PolymarketEventDTO eventDto(String id, PolymarketMarketDTO... markets) {
        PolymarketEventDTO dto = new PolymarketEventDTO();
        dto.setId(id);
        dto.setTitle("Event " + id);
        dto.setSlug("event-" + id);
        dto.setVolume(new BigDecimal("1000"));
        dto.setMarkets(List.of(markets));
        return dto;
    }

    private static PolymarketMarketDTO marketDto(String id) {
        PolymarketMarketDTO dto = new PolymarketMarketDTO();
        dto.setId(id);
        dto.setQuestion("Market " + id + "?");
        dto.setSlug("market-" + id);
        dto.setOutcomes("[\"Yes\", \"No\"]");
        dto.setOutcomePrices("[\"0.35\", \"0.65\"]");
        return dto;
    }
}
