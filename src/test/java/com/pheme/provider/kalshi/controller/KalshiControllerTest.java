package com.pheme.provider.kalshi.controller;

import com.pheme.entity.KalshiEvent;
import com.pheme.entity.KalshiMarket;
import com.pheme.provider.kalshi.dto.KalshiIngestionResult;
import com.pheme.provider.kalshi.service.KalshiIngestionService;
import com.pheme.provider.kalshi.service.KalshiMarketService;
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
class KalshiControllerTest {

    @Mock
    private KalshiMarketService marketService;

    @Mock
    private KalshiIngestionService ingestionService;

    @InjectMocks
    private KalshiController kalshiController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(kalshiController).build();
    }

    @Test
    void getEventsReturnsAllEvents() throws Exception {
        when(marketService.getEvents(null)).thenReturn(List.of(event("E1"), event("E2")));

        mockMvc.perform(get("/kalshi/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].eventTicker").value("E1"));
    }

    @Test
    void getEventsPassesSeriesTickerFilter() throws Exception {
        when(marketService.getEvents("KXFED")).thenReturn(List.of(event("E1")));

        mockMvc.perform(get("/kalshi/events").param("series_ticker", "KXFED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getEventReturnsEventWhenFound() throws Exception {
        when(marketService.getEvent("E1")).thenReturn(Optional.of(event("E1")));

        mockMvc.perform(get("/kalshi/events/E1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Event E1"));
    }

    @Test
    void getEventReturnsNotFoundWhenMissing() throws Exception {
        when(marketService.getEvent("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/kalshi/events/missing")).andExpect(status().isNotFound());
    }

    @Test
    void getMarketsForEventReturnsMarkets() throws Exception {
        when(marketService.getMarketsForEvent("E1")).thenReturn(List.of(market("M1"), market("M2")));

        mockMvc.perform(get("/kalshi/events/E1/markets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].ticker").value("M2"));
    }

    @Test
    void getMarketsReturnsAllMarkets() throws Exception {
        when(marketService.getMarkets(null)).thenReturn(List.of(market("M1")));

        mockMvc.perform(get("/kalshi/markets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ticker").value("M1"));
    }

    @Test
    void getMarketsPassesStatusFilter() throws Exception {
        when(marketService.getMarkets("active")).thenReturn(List.of(market("M1")));

        mockMvc.perform(get("/kalshi/markets").param("status", "active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getMarketReturnsMarketWhenFoundWithoutSerializingEvent() throws Exception {
        KalshiMarket market = market("M1");
        market.setEvent(event("E1"));
        when(marketService.getMarket("M1")).thenReturn(Optional.of(market));

        mockMvc.perform(get("/kalshi/markets/M1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("M1"))
                .andExpect(jsonPath("$.yesBid").value(0.42))
                .andExpect(jsonPath("$.event").doesNotExist());
    }

    @Test
    void getMarketReturnsNotFoundWhenMissing() throws Exception {
        when(marketService.getMarket("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/kalshi/markets/missing")).andExpect(status().isNotFound());
    }

    @Test
    void ingestReturnsCounts() throws Exception {
        when(ingestionService.ingest()).thenReturn(new KalshiIngestionResult(4, 9));

        mockMvc.perform(post("/kalshi/ingest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventsIngested").value(4))
                .andExpect(jsonPath("$.marketsIngested").value(9));
        verify(ingestionService).ingest();
    }

    @Test
    void ingestEventReturnsEventWhenFound() throws Exception {
        when(ingestionService.ingestEvent("E1")).thenReturn(event("E1"));

        mockMvc.perform(post("/kalshi/events/E1/ingest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.eventTicker").value("E1"));
    }

    @Test
    void ingestEventReturnsNotFoundWhenMissing() throws Exception {
        when(ingestionService.ingestEvent("missing")).thenReturn(null);

        mockMvc.perform(post("/kalshi/events/missing/ingest")).andExpect(status().isNotFound());
    }

    @Test
    void ingestMarketReturnsMarketWhenFound() throws Exception {
        when(ingestionService.ingestMarket("M1")).thenReturn(market("M1"));

        mockMvc.perform(post("/kalshi/markets/M1/ingest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("M1"));
    }

    @Test
    void ingestMarketReturnsNotFoundWhenMissing() throws Exception {
        when(ingestionService.ingestMarket("missing")).thenReturn(null);

        mockMvc.perform(post("/kalshi/markets/missing/ingest")).andExpect(status().isNotFound());
    }

    private static KalshiEvent event(String ticker) {
        KalshiEvent event = new KalshiEvent();
        event.setEventTicker(ticker);
        event.setTitle("Event " + ticker);
        return event;
    }

    private static KalshiMarket market(String ticker) {
        KalshiMarket market = new KalshiMarket();
        market.setTicker(ticker);
        market.setYesBid(new BigDecimal("0.42"));
        return market;
    }
}
