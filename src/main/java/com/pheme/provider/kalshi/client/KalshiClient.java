package com.pheme.provider.kalshi.client;

import com.pheme.provider.kalshi.dto.GetEventResponse;
import com.pheme.provider.kalshi.dto.GetEventsResponse;
import com.pheme.provider.kalshi.dto.GetMarketResponse;
import com.pheme.provider.kalshi.dto.GetMarketsResponse;
import com.pheme.provider.kalshi.dto.GetSeriesResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.Optional;

@Component
public class KalshiClient {

    private final WebClient webClient;

    public KalshiClient(@Qualifier("kalshiWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public GetEventsResponse getEvents(int limit, String cursor, String status, boolean withNestedMarkets) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/events")
                        .queryParam("limit", limit)
                        .queryParamIfPresent("cursor", Optional.ofNullable(blankToNull(cursor)))
                        .queryParamIfPresent("status", Optional.ofNullable(status))
                        .queryParam("with_nested_markets", withNestedMarkets)
                        .build())
                .retrieve()
                .bodyToMono(GetEventsResponse.class)
                .block();
    }

    public GetMarketsResponse getMarkets(int limit, String cursor, String status, String eventTicker) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path("/markets")
                        .queryParam("limit", limit)
                        .queryParamIfPresent("cursor", Optional.ofNullable(blankToNull(cursor)))
                        .queryParamIfPresent("status", Optional.ofNullable(status))
                        .queryParamIfPresent("event_ticker", Optional.ofNullable(eventTicker))
                        .build())
                .retrieve()
                .bodyToMono(GetMarketsResponse.class)
                .block();
    }

    public GetMarketsResponse getMarketsByTickers(Collection<String> tickers) {
        return getMarketsByTickers("/markets", tickers);
    }

    public GetMarketsResponse getHistoricalMarketsByTickers(Collection<String> tickers) {
        return getMarketsByTickers("/historical/markets", tickers);
    }

    private GetMarketsResponse getMarketsByTickers(String path, Collection<String> tickers) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder.path(path)
                        .queryParam("limit", tickers.size())
                        .queryParam("tickers", String.join(",", tickers))
                        .build())
                .retrieve()
                .bodyToMono(GetMarketsResponse.class)
                .block();
    }

    public GetEventResponse getEvent(String eventTicker) {
        return webClient.get()
                .uri("/events/{ticker}", eventTicker)
                .retrieve()
                .bodyToMono(GetEventResponse.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> Mono.empty())
                .block();
    }

    public GetMarketResponse getMarket(String marketTicker) {
        return webClient.get()
                .uri("/markets/{ticker}", marketTicker)
                .retrieve()
                .bodyToMono(GetMarketResponse.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> getHistoricalMarket(marketTicker))
                .block();
    }

    private Mono<GetMarketResponse> getHistoricalMarket(String marketTicker) {
        return webClient.get()
                .uri("/historical/markets/{ticker}", marketTicker)
                .retrieve()
                .bodyToMono(GetMarketResponse.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> Mono.empty());
    }

    public GetSeriesResponse getSeries(String seriesTicker) {
        return webClient.get()
                .uri("/series/{ticker}", seriesTicker)
                .retrieve()
                .bodyToMono(GetSeriesResponse.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex -> Mono.empty())
                .block();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
