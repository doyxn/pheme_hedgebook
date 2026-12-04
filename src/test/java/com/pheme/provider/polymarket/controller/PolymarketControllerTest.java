package com.pheme.provider.polymarket.controller;

import com.pheme.entity.PolymarketEvent;
import com.pheme.entity.PolymarketMarket;
import com.pheme.provider.polymarket.dto.PolymarketIngestionResult;
import com.pheme.provider.polymarket.service.PolymarketIngestionService;
import com.pheme.provider.polymarket.service.PolymarketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PolymarketControllerTest {

    @Mock
    private PolymarketService polymarketService;

    @Mock
    private PolymarketIngestionService ingestionService;

    @InjectMocks
    private PolymarketController polymarketController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(polymarketController).build();
    }

    @Test
    void getEventsReturnsEvents() throws Exception {
        when(polymarketService.getEvents()).thenReturn(List.of(event("e1"), event("e2")));

        mockMvc.perform(get("/polymarket/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].polymarketId").value("e1"))
                .andExpect(jsonPath("$[1].polymarketId").value("e2"));
    }

    @Test
    void getEventReturnsEventWhenFound() throws Exception {
        when(polymarketService.getEvent("e1")).thenReturn(Optional.of(event("e1")));

        mockMvc.perform(get("/polymarket/events/e1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.polymarketId").value("e1"))
                .andExpect(jsonPath("$.title").value("Event e1"));
    }

    @Test
    void getEventReturnsNotFoundWhenMissing() throws Exception {
        when(polymarketService.getEvent("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/polymarket/events/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getEventBySlugReturnsEventWhenFound() throws Exception {
        when(polymarketService.getEventBySlug("event-e1")).thenReturn(Optional.of(event("e1")));

        mockMvc.perform(get("/polymarket/events/slug/event-e1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("event-e1"));
    }

    @Test
    void getEventBySlugReturnsNotFoundWhenMissing() throws Exception {
        when(polymarketService.getEventBySlug("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/polymarket/events/slug/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getMarketsForEventReturnsMarkets() throws Exception {
        when(polymarketService.getMarketsForEvent("e1")).thenReturn(List.of(market("m1"), market("m2")));

        mockMvc.perform(get("/polymarket/events/e1/markets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].polymarketId").value("m1"));
    }

    @Test
    void getMarketsReturnsMarkets() throws Exception {
        when(polymarketService.getMarkets()).thenReturn(List.of(market("m1")));

        mockMvc.perform(get("/polymarket/markets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].question").value("Market m1?"));
    }

    @Test
    void getMarketReturnsMarketWhenFound() throws Exception {
        when(polymarketService.getMarket("m1")).thenReturn(Optional.of(market("m1")));

        mockMvc.perform(get("/polymarket/markets/m1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.polymarketId").value("m1"))
                .andExpect(jsonPath("$.yesPrice").value(0.35));
    }

    @Test
    void getMarketReturnsNotFoundWhenMissing() throws Exception {
        when(polymarketService.getMarket("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/polymarket/markets/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getMarketBySlugReturnsMarketWhenFound() throws Exception {
        when(polymarketService.getMarketBySlug("market-m1")).thenReturn(Optional.of(market("m1")));

        mockMvc.perform(get("/polymarket/markets/slug/market-m1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("market-m1"));
    }

    @Test
    void getMarketBySlugReturnsNotFoundWhenMissing() throws Exception {
        when(polymarketService.getMarketBySlug("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/polymarket/markets/slug/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void ingestTriggersIngestionAndReturnsCounts() throws Exception {
        when(ingestionService.ingest()).thenReturn(new PolymarketIngestionResult(5, 12));

        mockMvc.perform(post("/polymarket/ingest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventsIngested").value(5))
                .andExpect(jsonPath("$.marketsIngested").value(12));
        verify(ingestionService).ingest();
    }

    @Test
    void ingestEventReturnsEventWhenFound() throws Exception {
        when(ingestionService.ingestEvent("e1")).thenReturn(event("e1"));

        mockMvc.perform(post("/polymarket/events/e1/ingest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.polymarketId").value("e1"));
    }

    @Test
    void ingestEventReturnsNotFoundWhenMissing() throws Exception {
        when(ingestionService.ingestEvent("missing")).thenReturn(null);

        mockMvc.perform(post("/polymarket/events/missing/ingest"))
                .andExpect(status().isNotFound());
    }

    @Test
    void ingestMarketReturnsMarketWhenFound() throws Exception {
        when(ingestionService.ingestMarket("m1")).thenReturn(market("m1"));

        mockMvc.perform(post("/polymarket/markets/m1/ingest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.polymarketId").value("m1"));
    }

    @Test
    void ingestMarketReturnsNotFoundWhenMissing() throws Exception {
        when(ingestionService.ingestMarket("missing")).thenReturn(null);

        mockMvc.perform(post("/polymarket/markets/missing/ingest"))
                .andExpect(status().isNotFound());
    }

    private static PolymarketEvent event(String polymarketId) {
        PolymarketEvent event = new PolymarketEvent();
        event.setPolymarketId(polymarketId);
        event.setTitle("Event " + polymarketId);
        event.setSlug("event-" + polymarketId);
        return event;
    }

    private static PolymarketMarket market(String polymarketId) {
        PolymarketMarket market = new PolymarketMarket();
        market.setPolymarketId(polymarketId);
        market.setQuestion("Market " + polymarketId + "?");
        market.setSlug("market-" + polymarketId);
        market.setYesPrice(new BigDecimal("0.35"));
        return market;
    }
}
