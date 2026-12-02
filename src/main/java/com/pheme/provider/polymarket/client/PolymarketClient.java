package com.pheme.provider.polymarket.client;

import com.pheme.provider.polymarket.dto.PolymarketEventDTO;
import com.pheme.provider.polymarket.dto.PolymarketMarketDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class PolymarketClient {

    private static final ParameterizedTypeReference<List<PolymarketEventDTO>> EVENT_LIST =
            new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<PolymarketMarketDTO>> MARKET_LIST =
            new ParameterizedTypeReference<>() {};

    private final WebClient webClient;

    public PolymarketClient(@Qualifier("polymarketWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<PolymarketEventDTO> getEvents(int limit, int offset, boolean active, boolean closed) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/events")
                        .queryParam("limit", limit)
                        .queryParam("offset", offset)
                        .queryParam("active", active)
                        .queryParam("closed", closed)
                        .build())
                .retrieve()
                .bodyToMono(EVENT_LIST)
                .block();
    }

    public List<PolymarketMarketDTO> getMarkets(int limit, int offset, boolean active, boolean closed) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/markets")
                        .queryParam("limit", limit)
                        .queryParam("offset", offset)
                        .queryParam("active", active)
                        .queryParam("closed", closed)
                        .build())
                .retrieve()
                .bodyToMono(MARKET_LIST)
                .block();
    }

    public PolymarketEventDTO getEvent(String id) {
        return webClient.get()
                .uri("/events/{id}", id)
                .retrieve()
                .bodyToMono(PolymarketEventDTO.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> Mono.empty())
                .block();
    }

    public PolymarketMarketDTO getMarket(String id) {
        return webClient.get()
                .uri("/markets/{id}", id)
                .retrieve()
                .bodyToMono(PolymarketMarketDTO.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> Mono.empty())
                .block();
    }

    public PolymarketEventDTO getEventBySlug(String slug) {
        return webClient.get()
                .uri("/events/slug/{slug}", slug)
                .retrieve()
                .bodyToMono(PolymarketEventDTO.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> Mono.empty())
                .block();
    }

    public PolymarketMarketDTO getMarketBySlug(String slug) {
        return webClient.get()
                .uri("/markets/slug/{slug}", slug)
                .retrieve()
                .bodyToMono(PolymarketMarketDTO.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> Mono.empty())
                .block();
    }
}
