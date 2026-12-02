package com.pheme.provider.polymarket.client;

import com.pheme.provider.polymarket.dto.PolymarketEventDTO;
import com.pheme.provider.polymarket.dto.PolymarketMarketDTO;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class PolymarketClientTest {

    private static final String MARKET_JSON = """
            {"id":"516950","question":"Kraken IPO in 2025?","slug":"kraken-ipo-in-2025",
             "outcomes":"[\\"Yes\\", \\"No\\"]","outcomePrices":"[\\"0.1\\", \\"0.9\\"]",
             "volume":"494516.53","liquidity":"1200.5","active":true,"closed":false,
             "endDate":"2025-12-31T12:00:00Z","closedTime":"2026-01-01 07:30:39+00","unknownField":1}
            """;

    private static final String EVENT_JSON = """
            {"id":"16183","ticker":"kraken-ipo","slug":"kraken-ipo","title":"Kraken IPO by ___ ?",
             "volume":1640541.199698,"openInterest":59266.68,"active":true,"closed":false,
             "startDate":"2024-12-31T19:05:45.901363Z","tags":[{"id":"21","label":"Crypto","slug":"crypto"}],
             "markets":[%s]}
            """.formatted(MARKET_JSON);

    private final AtomicReference<ClientRequest> lastRequest = new AtomicReference<>();

    private PolymarketClient clientReturning(String body) {
        return clientReturning(HttpStatus.OK, body);
    }

    private PolymarketClient clientReturning(HttpStatus status, String body) {
        WebClient webClient = WebClient.builder()
                .baseUrl("https://gamma-api.polymarket.com")
                .exchangeFunction(request -> {
                    lastRequest.set(request);
                    return Mono.just(ClientResponse.create(status)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .body(body)
                            .build());
                })
                .build();
        return new PolymarketClient(webClient);
    }

    @Test
    void getEventsSendsPagingParamsAndParsesEvents() {
        List<PolymarketEventDTO> events = clientReturning("[" + EVENT_JSON + "]").getEvents(50, 100, true, false);

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/events");
        assertThat(lastRequest.get().url().getQuery()).isEqualTo("limit=50&offset=100&active=true&closed=false");
        assertThat(events).hasSize(1);
        PolymarketEventDTO event = events.get(0);
        assertThat(event.getId()).isEqualTo("16183");
        assertThat(event.getVolume()).isEqualByComparingTo("1640541.199698");
        assertThat(event.getTags()).extracting("label").containsExactly("Crypto");
        assertThat(event.getMarkets()).extracting(PolymarketMarketDTO::getId).containsExactly("516950");
    }

    @Test
    void getMarketsSendsPagingParamsAndParsesStringNumbers() {
        List<PolymarketMarketDTO> markets = clientReturning("[" + MARKET_JSON + "]").getMarkets(10, 0, true, true);

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/markets");
        assertThat(lastRequest.get().url().getQuery()).isEqualTo("limit=10&offset=0&active=true&closed=true");
        assertThat(markets).hasSize(1);
        assertThat(markets.get(0).getVolume()).isEqualByComparingTo("494516.53");
        assertThat(markets.get(0).getOutcomePrices()).isEqualTo("[\"0.1\", \"0.9\"]");
    }

    @Test
    void getEventCallsEventById() {
        PolymarketEventDTO event = clientReturning(EVENT_JSON).getEvent("16183");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/events/16183");
        assertThat(event.getTitle()).isEqualTo("Kraken IPO by ___ ?");
    }

    @Test
    void getMarketCallsMarketById() {
        PolymarketMarketDTO market = clientReturning(MARKET_JSON).getMarket("516950");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/markets/516950");
        assertThat(market.getQuestion()).isEqualTo("Kraken IPO in 2025?");
    }

    @Test
    void getEventBySlugCallsSlugEndpoint() {
        PolymarketEventDTO event = clientReturning(EVENT_JSON).getEventBySlug("kraken-ipo");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/events/slug/kraken-ipo");
        assertThat(event.getSlug()).isEqualTo("kraken-ipo");
    }

    @Test
    void getMarketBySlugCallsSlugEndpoint() {
        PolymarketMarketDTO market = clientReturning(MARKET_JSON).getMarketBySlug("kraken-ipo-in-2025");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/markets/slug/kraken-ipo-in-2025");
        assertThat(market.getSlug()).isEqualTo("kraken-ipo-in-2025");
    }

    @Test
    void singleItemLookupsReturnNullWhenGammaReturns404() {
        PolymarketClient client = clientReturning(HttpStatus.NOT_FOUND, "{\"type\":\"not found error\",\"error\":\"id not found\"}");

        assertThat(client.getEvent("missing")).isNull();
        assertThat(client.getMarket("missing")).isNull();
        assertThat(client.getEventBySlug("missing")).isNull();
        assertThat(client.getMarketBySlug("missing")).isNull();
    }

    @Test
    void singleItemLookupsStillThrowOnServerErrors() {
        PolymarketClient client = clientReturning(HttpStatus.INTERNAL_SERVER_ERROR, "{}");

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> client.getEvent("16183"))
                .isInstanceOf(org.springframework.web.reactive.function.client.WebClientResponseException.InternalServerError.class);
    }
}
