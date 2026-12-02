package com.pheme.provider.polymarket.repository;

import com.pheme.entity.PolymarketEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PolymarketEventRepository extends JpaRepository<PolymarketEvent, Long> {
    Optional<PolymarketEvent> findByPolymarketId(String polymarketId);

    Optional<PolymarketEvent> findBySlug(String slug);

    List<PolymarketEvent> findByClosedFalse();
}
