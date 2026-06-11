package com.student.stocktracker;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// This model class represents a price alert that the user sets up.
// For example: "Alert me when AAPL hits $200.00"
// Hibernate will create the "price_alerts" table in MySQL from this class.
@Entity
@Table(name = "price_alerts")
public class PriceAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The stock ticker symbol for this alert, e.g. "AAPL"
    @Column(name = "ticker", nullable = false, length = 10)
    private String ticker;

    // The price the user wants to be notified at
    @Column(name = "target_price", nullable = false)
    private Double targetPrice;

    // JPA requires this empty constructor
    public PriceAlert() {
    }

    public PriceAlert(String ticker, Double targetPrice) {
        this.ticker = ticker;
        this.targetPrice = targetPrice;
    }

    // Getters and setters -- needed by Jackson to convert this object to JSON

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

    public Double getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(Double targetPrice) {
        this.targetPrice = targetPrice;
    }
}
