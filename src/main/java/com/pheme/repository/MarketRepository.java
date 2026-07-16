package com.pheme.repository;

import com.pheme.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarketRepository extends JpaRepository<Company, String> {
}