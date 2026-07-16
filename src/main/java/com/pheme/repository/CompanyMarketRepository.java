package com.pheme.repository;

import com.pheme.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyMarketRepository extends JpaRepository<Company, String> {
}