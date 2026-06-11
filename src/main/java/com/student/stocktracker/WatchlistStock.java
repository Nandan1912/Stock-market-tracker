package com.student.stocktracker;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// This model class represents a stock that the user wants to watch.
// JPA/Hibernate will automatically create the "watchlist_stocks" table in MySQL
// based on the fields defined in this class.
@Entity
@Table(name = "watchlist_stocks")
public class WatchlistStock {

    // @Id marks this field as the primary key in the database
    // @GeneratedValue means MySQL auto-increments this number for each new row
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The stock ticker symbol, e.g. "AAPL", "TSLA", "MSFT"
    // We store it as uppercase and make it unique so users can't add the same stock twice
    @Column(name = "ticker", nullable = false, unique = true, length = 10)
    private String ticker;

    // JPA requires a no-argument constructor to exist in every entity class
    public WatchlistStock() {
    }

    // Convenience constructor so we can do: new WatchlistStock("AAPL")
    public WatchlistStock(String ticker) {
        this.ticker = ticker;
    }

    // Getters and setters below -- needed by Spring/Jackson to serialize to JSON

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicker() {
        return ticker;
    }

    public void setTicker(String ticker) {
        this.ticker = ticker;
    }
}
