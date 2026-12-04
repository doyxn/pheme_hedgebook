package com.pheme.provider.kalshi.repository;

import com.pheme.entity.KalshiEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KalshiEventRepository extends JpaRepository<KalshiEvent, Long> {
    Optional<KalshiEvent> findByEventTicker(String eventTicker);

    List<KalshiEvent> findBySeriesTicker(String seriesTicker);
}
