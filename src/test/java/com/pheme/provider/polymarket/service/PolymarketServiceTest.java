package com.pheme.provider.polymarket.service;

import com.pheme.entity.PolymarketEvent;
import com.pheme.entity.PolymarketMarket;
import com.pheme.provider.polymarket.repository.PolymarketEventRepository;
import com.pheme.provider.polymarket.repository.PolymarketMarketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolymarketServiceTest {

    @Mock
    private PolymarketEventRepository eventRepository;

    @Mock
    private PolymarketMarketRepository marketRepository;

    @InjectMocks
    private PolymarketService polymarketService;

    @Test
    void getEventsReturnsAllEvents() {
        List<PolymarketEvent> events = List.of(event("1"), event("2"));
        when(eventRepository.findAll()).thenReturn(events);

        assertThat(polymarketService.getEvents()).isEqualTo(events);
        verify(eventRepository).findAll();
    }

    @Test
    void getEventReturnsEventWhenFound() {
        PolymarketEvent event = event("16183");
        when(eventRepository.findByPolymarketId("16183")).thenReturn(Optional.of(event));

        assertThat(polymarketService.getEvent("16183")).contains(event);
    }

    @Test
    void getEventReturnsEmptyWhenMissing() {
        when(eventRepository.findByPolymarketId("missing")).thenReturn(Optional.empty());

        assertThat(polymarketService.getEvent("missing")).isEmpty();
    }

    @Test
    void getEventBySlugReturnsEventWhenFound() {
        PolymarketEvent event = event("16183");
        when(eventRepository.findBySlug("kraken-ipo")).thenReturn(Optional.of(event));

        assertThat(polymarketService.getEventBySlug("kraken-ipo")).contains(event);
    }

    @Test
    void getEventBySlugReturnsEmptyWhenMissing() {
        when(eventRepository.findBySlug("missing")).thenReturn(Optional.empty());

        assertThat(polymarketService.getEventBySlug("missing")).isEmpty();
    }

    @Test
    void getMarketsReturnsAllMarkets() {
        List<PolymarketMarket> markets = List.of(market("1"), market("2"));
        when(marketRepository.findAll()).thenReturn(markets);

        assertThat(polymarketService.getMarkets()).isEqualTo(markets);
        verify(marketRepository).findAll();
    }

    @Test
    void getMarketReturnsMarketWhenFound() {
        PolymarketMarket market = market("516950");
        when(marketRepository.findByPolymarketId("516950")).thenReturn(Optional.of(market));

        assertThat(polymarketService.getMarket("516950")).contains(market);
    }

    @Test
    void getMarketReturnsEmptyWhenMissing() {
        when(marketRepository.findByPolymarketId("missing")).thenReturn(Optional.empty());

        assertThat(polymarketService.getMarket("missing")).isEmpty();
    }

    @Test
    void getMarketBySlugReturnsMarketWhenFound() {
        PolymarketMarket market = market("516950");
        when(marketRepository.findBySlug("kraken-ipo-in-2025")).thenReturn(Optional.of(market));

        assertThat(polymarketService.getMarketBySlug("kraken-ipo-in-2025")).contains(market);
    }

    @Test
    void getMarketBySlugReturnsEmptyWhenMissing() {
        when(marketRepository.findBySlug("missing")).thenReturn(Optional.empty());

        assertThat(polymarketService.getMarketBySlug("missing")).isEmpty();
    }

    @Test
    void getMarketsForEventReturnsMarketsLinkedToEvent() {
        List<PolymarketMarket> markets = List.of(market("1"), market("2"));
        when(marketRepository.findByEventPolymarketId("16183")).thenReturn(markets);

        assertThat(polymarketService.getMarketsForEvent("16183")).isEqualTo(markets);
    }

    private static PolymarketEvent event(String polymarketId) {
        PolymarketEvent event = new PolymarketEvent();
        event.setPolymarketId(polymarketId);
        return event;
    }

    private static PolymarketMarket market(String polymarketId) {
        PolymarketMarket market = new PolymarketMarket();
        market.setPolymarketId(polymarketId);
        return market;
    }
}
