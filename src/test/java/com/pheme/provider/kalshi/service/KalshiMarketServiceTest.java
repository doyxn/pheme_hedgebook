package com.pheme.provider.kalshi.service;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.provider.kalshi.repository.KalshiEventRepository;
import com.pheme.provider.kalshi.repository.KalshiMarketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KalshiMarketServiceTest {

    @Mock
    private KalshiEventRepository eventRepository;

    @Mock
    private KalshiMarketRepository marketRepository;

    @InjectMocks
    private KalshiMarketService marketService;

    @Test
    void getEventsReturnsAllEventsWithoutSeriesFilter() {
        List<KalshiEvent> events = List.of(event("E1"), event("E2"));
        when(eventRepository.findAll()).thenReturn(events);

        assertThat(marketService.getEvents(null)).isEqualTo(events);
        verify(eventRepository, never()).findBySeriesTicker(null);
    }

    @Test
    void getEventsFiltersBySeriesTicker() {
        List<KalshiEvent> events = List.of(event("E1"));
        when(eventRepository.findBySeriesTicker("KXFED")).thenReturn(events);

        assertThat(marketService.getEvents("KXFED")).isEqualTo(events);
        verify(eventRepository, never()).findAll();
    }

    @Test
    void getEventReturnsEventWhenFound() {
        KalshiEvent event = event("E1");
        when(eventRepository.findByEventTicker("E1")).thenReturn(Optional.of(event));

        assertThat(marketService.getEvent("E1")).contains(event);
    }

    @Test
    void getEventReturnsEmptyWhenMissing() {
        when(eventRepository.findByEventTicker("missing")).thenReturn(Optional.empty());

        assertThat(marketService.getEvent("missing")).isEmpty();
    }

    @Test
    void getMarketsReturnsAllMarketsWithoutStatusFilter() {
        List<KalshiMarket> markets = List.of(market("M1"));
        when(marketRepository.findAll()).thenReturn(markets);

        assertThat(marketService.getMarkets(null)).isEqualTo(markets);
    }

    @Test
    void getMarketsFiltersByStatus() {
        List<KalshiMarket> markets = List.of(market("M1"));
        when(marketRepository.findByStatus("active")).thenReturn(markets);

        assertThat(marketService.getMarkets("active")).isEqualTo(markets);
        verify(marketRepository, never()).findAll();
    }

    @Test
    void getMarketReturnsMarketWhenFound() {
        KalshiMarket market = market("M1");
        when(marketRepository.findByTicker("M1")).thenReturn(Optional.of(market));

        assertThat(marketService.getMarket("M1")).contains(market);
    }

    @Test
    void getMarketReturnsEmptyWhenMissing() {
        when(marketRepository.findByTicker("missing")).thenReturn(Optional.empty());

        assertThat(marketService.getMarket("missing")).isEmpty();
    }

    @Test
    void getMarketsForEventReturnsEventMarkets() {
        List<KalshiMarket> markets = List.of(market("M1"), market("M2"));
        when(marketRepository.findByEventTicker("E1")).thenReturn(markets);

        assertThat(marketService.getMarketsForEvent("E1")).isEqualTo(markets);
    }

    private static KalshiEvent event(String ticker) {
        KalshiEvent event = new KalshiEvent();
        event.setEventTicker(ticker);
        return event;
    }

    private static KalshiMarket market(String ticker) {
        KalshiMarket market = new KalshiMarket();
        market.setTicker(ticker);
        return market;
    }
}
