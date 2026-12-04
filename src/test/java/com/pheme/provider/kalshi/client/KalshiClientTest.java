package com.pheme.provider.kalshi.client;

import com.pheme.provider.kalshi.dto.GetEventResponse;
import com.pheme.provider.kalshi.dto.GetEventsResponse;
import com.pheme.provider.kalshi.dto.GetMarketResponse;
import com.pheme.provider.kalshi.dto.GetMarketsResponse;
import com.pheme.provider.kalshi.dto.GetSeriesResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class KalshiClientTest {

    private static final String MARKET_JSON = """
            {"ticker":"KXELONMARS-99","event_ticker":"KXELONMARS-99","market_type":"binary","status":"active",
             "title":"Will Elon Musk visit Mars?","yes_bid_dollars":"0.1000","no_ask_dollars":"0.9000",
             "last_price_dollars":"0.1000","volume_fp":"128403.54","open_interest_fp":"39849.84",
             "close_time":"2099-08-01T04:59:00Z","floor_strike":3.5,"settlement_bounds_type":"default"}
            """;

    private static final String EVENT_JSON = """
            {"event_ticker":"KXELONMARS-99","series_ticker":"KXELONMARS","title":"Will Elon Musk visit Mars?",
             "sub_title":"Before 2099","category":"Science and Technology","mutually_exclusive":false,
             "last_updated_ts":"2026-11-30T23:22:10.994921Z","markets":[%s]}
            """.formatted(MARKET_JSON);

    private final AtomicReference<ClientRequest> lastRequest = new AtomicReference<>();

    private KalshiClient clientReturning(HttpStatus status, String body) {
        WebClient webClient = WebClient.builder()
                .baseUrl("https://api.elections.kalshi.com/trade-api/v2")
                .exchangeFunction(request -> {
                    lastRequest.set(request);
                    return Mono.just(ClientResponse.create(status)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .body(body)
                            .build());
                })
                .build();
        return new KalshiClient(webClient);
    }

    private KalshiClient clientReturning(String body) {
        return clientReturning(HttpStatus.OK, body);
    }

    @Test
    void getEventsSendsQueryParamsAndParsesNestedMarkets() {
        GetEventsResponse response = clientReturning("{\"events\":[" + EVENT_JSON + "],\"cursor\":\"abc\",\"milestones\":[]}")
                .getEvents(200, "prev", "open", true);

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/trade-api/v2/events");
        assertThat(lastRequest.get().url().getQuery())
                .isEqualTo("limit=200&cursor=prev&status=open&with_nested_markets=true");
        assertThat(response.getCursor()).isEqualTo("abc");
        assertThat(response.getEvents().get(0).getTitle()).isEqualTo("Will Elon Musk visit Mars?");
        assertThat(response.getEvents().get(0).getMarkets().get(0).getStatus()).isEqualTo("active");
        assertThat(response.getEvents().get(0).getMarkets().get(0).getFloorStrike()).isEqualTo(3.5);
    }

    @Test
    void getEventsOmitsBlankCursor() {
        clientReturning("{\"events\":[]}").getEvents(50, "", null, false);

        assertThat(lastRequest.get().url().getQuery()).isEqualTo("limit=50&with_nested_markets=false");
    }

    @Test
    void getMarketsSendsFilters() {
        GetMarketsResponse response = clientReturning("{\"markets\":[" + MARKET_JSON + "],\"cursor\":\"\"}")
                .getMarkets(100, null, "open", "KXELONMARS-99");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/trade-api/v2/markets");
        assertThat(lastRequest.get().url().getQuery()).isEqualTo("limit=100&status=open&event_ticker=KXELONMARS-99");
        assertThat(response.getMarkets().get(0).getVolumeFp()).isEqualTo("128403.54");
    }

    @Test
    void getMarketsByTickersJoinsTickers() {
        clientReturning("{\"markets\":[]}").getMarketsByTickers(List.of("A", "B"));

        assertThat(lastRequest.get().url().getQuery()).isEqualTo("limit=2&tickers=A,B");
    }

    @Test
    void getEventParsesEventAndMarkets() {
        GetEventResponse response = clientReturning("{\"event\":" + EVENT_JSON + ",\"markets\":[" + MARKET_JSON + "]}")
                .getEvent("KXELONMARS-99");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/trade-api/v2/events/KXELONMARS-99");
        assertThat(response.getEvent().getSeriesTicker()).isEqualTo("KXELONMARS");
        assertThat(response.getMarkets()).hasSize(1);
    }

    @Test
    void getMarketParsesMarketWrapper() {
        GetMarketResponse response = clientReturning("{\"market\":" + MARKET_JSON + "}").getMarket("KXELONMARS-99");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/trade-api/v2/markets/KXELONMARS-99");
        assertThat(response.getMarket().getYesBidDollars()).isEqualTo("0.1000");
    }

    @Test
    void getSeriesParsesSnakeCaseFields() {
        GetSeriesResponse response = clientReturning(
                "{\"series\":{\"ticker\":\"KXFED\",\"title\":\"Fed\",\"fee_type\":\"quadratic\",\"fee_multiplier\":1.0,"
                        + "\"settlement_sources\":[{\"name\":\"Fed\",\"url\":\"https://fed.gov\"}]}}")
                .getSeries("KXFED");

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/trade-api/v2/series/KXFED");
        assertThat(response.getSeries().getFeeType()).isEqualTo("quadratic");
        assertThat(response.getSeries().getSettlementSources()).hasSize(1);
    }

    @Test
    void getHistoricalMarketsByTickersUsesHistoricalEndpoint() {
        clientReturning("{\"markets\":[]}").getHistoricalMarketsByTickers(List.of("A"));

        assertThat(lastRequest.get().url().getPath()).isEqualTo("/trade-api/v2/historical/markets");
        assertThat(lastRequest.get().url().getQuery()).isEqualTo("limit=1&tickers=A");
    }

    @Test
    void getMarketFallsBackToHistoricalMarketOn404() {
        List<String> paths = new java.util.ArrayList<>();
        WebClient webClient = WebClient.builder()
                .baseUrl("https://api.elections.kalshi.com/trade-api/v2")
                .exchangeFunction(request -> {
                    paths.add(request.url().getPath());
                    boolean historical = request.url().getPath().contains("/historical/");
                    return Mono.just(ClientResponse.create(historical ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .body(historical ? "{\"market\":" + MARKET_JSON + "}" : "{}")
                            .build());
                })
                .build();

        GetMarketResponse response = new KalshiClient(webClient).getMarket("KXELONMARS-99");

        assertThat(paths).containsExactly(
                "/trade-api/v2/markets/KXELONMARS-99", "/trade-api/v2/historical/markets/KXELONMARS-99");
        assertThat(response.getMarket().getTicker()).isEqualTo("KXELONMARS-99");
    }

    @Test
    void singleItemLookupsReturnNullOn404() {
        KalshiClient client = clientReturning(HttpStatus.NOT_FOUND, "{\"error\":{\"code\":\"not_found\"}}");

        assertThat(client.getEvent("missing")).isNull();
        assertThat(client.getMarket("missing")).isNull();
        assertThat(client.getSeries("missing")).isNull();
    }

    @Test
    void singleItemLookupsThrowOnServerErrors() {
        KalshiClient client = clientReturning(HttpStatus.INTERNAL_SERVER_ERROR, "{}");

        assertThatThrownBy(() -> client.getMarket("M1"))
                .isInstanceOf(WebClientResponseException.InternalServerError.class);
    }
}
