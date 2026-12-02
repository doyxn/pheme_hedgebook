package com.pheme.provider.polymarket.repository;

import com.pheme.entity.PolymarketMarket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PolymarketMarketRepository extends JpaRepository<PolymarketMarket, Long> {
    Optional<PolymarketMarket> findByPolymarketId(String polymarketId);

    Optional<PolymarketMarket> findBySlug(String slug);

    List<PolymarketMarket> findByEventPolymarketId(String eventPolymarketId);
}
