package com.pheme.provider.kalshi.client;

import com.pheme.provider.kalshi.dto.KalshiEventDTO;
import com.pheme.provider.kalshi.dto.KalshiEventsResponse;
import com.pheme.provider.kalshi.dto.KalshiMarketDTO;
import com.pheme.provider.kalshi.dto.KalshiMarketsResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Collections;
import java.util.List;

@Component
public class KalshiClient {

    private final WebClient webClient;

    public KalshiClient(@Qualifier("kalshiWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public KalshiEventsResponse getEvents() {
        return webClient.get()
                .uri("/events")
                .retrieve()
                .bodyToMono(KalshiEventsResponse.class)
                .block();
    }

    public KalshiMarketsResponse getMarkets() {
        return webClient.get()
                .uri("/markets")
                .retrieve()
                .bodyToMono(KalshiMarketsResponse.class)
                .block();
    }

    public KalshiEventDTO getEvent(String eventTicker) {
        return webClient.get()
                .uri("/events/{ticker}", eventTicker)
                .retrieve()
                .bodyToMono(KalshiEventDTO.class)
                .block();
    }

    public KalshiMarketDTO getMarket(String marketTicker) {
        return webClient.get()
                .uri("/markets/{ticker}", marketTicker)
                .retrieve()
                .bodyToMono(KalshiMarketDTO.class)
                .block();
    }
}
