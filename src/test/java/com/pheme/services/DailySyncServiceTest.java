package com.pheme.services;

import com.pheme.provider.kalshi.dto.KalshiIngestionResult;
import com.pheme.provider.kalshi.service.KalshiIngestionService;
import com.pheme.provider.polymarket.dto.PolymarketIngestionResult;
import com.pheme.provider.polymarket.service.PolymarketIngestionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DailySyncServiceTest {

    @Mock
    private KalshiIngestionService kalshiIngestionService;

    @Mock
    private PolymarketIngestionService polymarketIngestionService;

    @InjectMocks
    private DailySyncService dailySyncService;

    @Test
    void runSyncsKalshiThenPolymarketAndReturnsBothResults() {
        when(kalshiIngestionService.ingest()).thenReturn(new KalshiIngestionResult(3, 10));
        when(polymarketIngestionService.ingest()).thenReturn(new PolymarketIngestionResult(2, 5));

        DailySyncResult result = dailySyncService.run();

        InOrder order = inOrder(kalshiIngestionService, polymarketIngestionService);
        order.verify(kalshiIngestionService).ingest();
        order.verify(polymarketIngestionService).ingest();
        assertThat(result.kalshi()).isEqualTo(new KalshiIngestionResult(3, 10));
        assertThat(result.polymarket()).isEqualTo(new PolymarketIngestionResult(2, 5));
        assertThat(result.startedAt()).isNotNull();
        assertThat(result.finishedAt()).isAfterOrEqualTo(result.startedAt());
    }

    @Test
    void runStillSyncsPolymarketWhenKalshiFails() {
        when(kalshiIngestionService.ingest()).thenThrow(new RuntimeException("kalshi down"));
        when(polymarketIngestionService.ingest()).thenReturn(new PolymarketIngestionResult(1, 1));

        DailySyncResult result = dailySyncService.run();

        assertThat(result.kalshi()).isNull();
        assertThat(result.polymarket()).isEqualTo(new PolymarketIngestionResult(1, 1));
    }

    @Test
    void runReturnsKalshiResultWhenPolymarketFails() {
        when(kalshiIngestionService.ingest()).thenReturn(new KalshiIngestionResult(4, 4));
        when(polymarketIngestionService.ingest()).thenThrow(new RuntimeException("polymarket down"));

        DailySyncResult result = dailySyncService.run();

        assertThat(result.kalshi()).isEqualTo(new KalshiIngestionResult(4, 4));
        assertThat(result.polymarket()).isNull();
    }
}
