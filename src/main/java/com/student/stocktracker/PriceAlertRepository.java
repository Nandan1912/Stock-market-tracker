package com.student.stocktracker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// JPA Repository for PriceAlert entity.
// Spring Data JPA will auto-implement all standard CRUD operations for us.
@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

    // Custom finder -- auto-generates SQL: SELECT * FROM price_alerts WHERE ticker = ?
    // This is useful if we ever want to look up all alerts for a specific stock ticker
    List<PriceAlert> findByTicker(String ticker);
}
