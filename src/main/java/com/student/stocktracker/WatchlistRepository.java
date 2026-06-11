package com.student.stocktracker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

// JPA Repository for the WatchlistStock entity.
// Spring Data JPA auto-generates all the standard database operations
// (save, findById, findAll, delete, etc.) -- no SQL needed!
@Repository
public interface WatchlistRepository extends JpaRepository<WatchlistStock, Long> {

    // Custom finder method -- Spring will automatically build the SQL query:
    // SELECT * FROM watchlist_stocks WHERE ticker = ?
    // Used to check if a ticker is already in the watchlist before adding it.
    Optional<WatchlistStock> findByTicker(String ticker);
}
