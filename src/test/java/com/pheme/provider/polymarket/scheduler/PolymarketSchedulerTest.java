package com.pheme.provider.polymarket.scheduler;

import com.pheme.provider.polymarket.service.PolymarketIngestionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PolymarketSchedulerTest {

    @Mock
    private PolymarketIngestionService ingestionService;

    @InjectMocks
    private PolymarketScheduler scheduler;

    @Test
    void runIngestionDelegatesToIngestionService() {
        scheduler.runIngestion();

        verify(ingestionService).ingest();
    }
}
