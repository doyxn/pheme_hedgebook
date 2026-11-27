package com.pheme.provider.kalshi.repository;

import com.pheme.entity.KalshiMarket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KalshiMarketRepository extends JpaRepository<KalshiMarket, Long> {
    Optional<KalshiMarket> findByTicker(String ticker);
}
