package com.pheme.provider.kalshi.repository;

import com.pheme.entity.KalshiMarket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface KalshiMarketRepository extends JpaRepository<KalshiMarket, Long> {
    Optional<KalshiMarket> findByTicker(String ticker);

    List<KalshiMarket> findByEventTicker(String eventTicker);

    List<KalshiMarket> findByStatus(String status);

    List<KalshiMarket> findByStatusNotIn(Collection<String> statuses);
}
