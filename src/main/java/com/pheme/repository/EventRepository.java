package com.pheme.repository;

import com.pheme.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Company, String> {
}