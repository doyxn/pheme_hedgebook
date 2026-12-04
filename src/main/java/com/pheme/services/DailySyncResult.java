package com.pheme.services;

import com.pheme.provider.kalshi.dto.KalshiIngestionResult;
import com.pheme.provider.polymarket.dto.PolymarketIngestionResult;

import java.time.OffsetDateTime;

/*
a provider result is null when that provider's sync threw
 */
public record DailySyncResult(KalshiIngestionResult kalshi,
                              PolymarketIngestionResult polymarket,
                              OffsetDateTime startedAt,
                              OffsetDateTime finishedAt) {
}
