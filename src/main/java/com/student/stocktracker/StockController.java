package com.student.stocktracker;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// This is our single REST controller -- all API endpoints live here.
// @RestController means every method returns JSON (not an HTML page).
// @RequestMapping("/api") is the base path for all endpoints in this class.
// @CrossOrigin allows our HTML frontend to call these endpoints from any origin.
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StockController {

    // Spring injects these automatically because of @Autowired
    @Autowired
    private StockService stockService;

    @Autowired
    private WatchlistRepository watchlistRepository;

    @Autowired
    private PriceAlertRepository priceAlertRepository;

    // -----------------------------------------------------------------------
    // STOCK SEARCH ENDPOINTS
    // -----------------------------------------------------------------------

    // GET /api/stocks/{ticker}
    // This endpoint calls Alpha Vantage and returns the current stock price info.
    // Example: GET /api/stocks/AAPL
    @GetMapping("/stocks/{ticker}")
    public ResponseEntity<?> searchStock(@PathVariable String ticker) {
        try {
            Map<String, Object> stockData = stockService.getStockQuote(ticker.toUpperCase().trim());
            return ResponseEntity.ok(stockData);
        } catch (Exception e) {
            // Return a simple error map -- the frontend checks for the "error" key
            System.err.println("[StockController] Error fetching stock: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // GET /api/stocks/{ticker}/history
    // Returns last 7 days of closing prices for the Chart.js line chart.
    // Example: GET /api/stocks/AAPL/history
    @GetMapping("/stocks/{ticker}/history")
    public ResponseEntity<?> getStockHistory(@PathVariable String ticker) {
        try {
            Map<String, Object> historyData = stockService.getStockHistory(ticker.toUpperCase().trim());
            return ResponseEntity.ok(historyData);
        } catch (Exception e) {
            System.err.println("[StockController] Error fetching history: " + e.getMessage());
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // -----------------------------------------------------------------------
    // WATCHLIST ENDPOINTS (read/write from MySQL database)
    // -----------------------------------------------------------------------

    // GET /api/watchlist
    // Returns all stocks saved in the watchlist table
    @GetMapping("/watchlist")
    public List<WatchlistStock> getWatchlist() {
        return watchlistRepository.findAll();
    }

    // POST /api/watchlist?ticker=AAPL
    // Adds a new stock ticker to the watchlist in MySQL
    @PostMapping("/watchlist")
    public ResponseEntity<?> addToWatchlist(@RequestParam String ticker) {
        String cleanTicker = ticker.trim().toUpperCase();

        if (cleanTicker.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Ticker cannot be empty."));
        }

        // Don't allow adding duplicates -- check database first
        if (watchlistRepository.findByTicker(cleanTicker).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", cleanTicker + " is already in your watchlist!"));
        }

        // Save the new stock to MySQL via JPA
        WatchlistStock saved = watchlistRepository.save(new WatchlistStock(cleanTicker));
        return ResponseEntity.ok(saved);
    }

    // DELETE /api/watchlist/{id}
    // Removes a stock from the watchlist by its database ID
    @DeleteMapping("/watchlist/{id}")
    public ResponseEntity<?> removeFromWatchlist(@PathVariable Long id) {
        if (!watchlistRepository.existsById(id)) {
            return ResponseEntity.status(404).body(Map.of("error", "Watchlist item not found."));
        }
        watchlistRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Stock removed from watchlist."));
    }

    // -----------------------------------------------------------------------
    // PRICE ALERT ENDPOINTS (read/write from MySQL database)
    // -----------------------------------------------------------------------

    // GET /api/alerts
    // Returns all active price alerts from MySQL
    @GetMapping("/alerts")
    public List<PriceAlert> getAlerts() {
        return priceAlertRepository.findAll();
    }

    // POST /api/alerts
    // Creates a new price alert. Expects JSON body: { "ticker": "AAPL", "targetPrice": 200.00 }
    @PostMapping("/alerts")
    public ResponseEntity<?> addAlert(@RequestBody PriceAlert alert) {
        // Basic validation -- just check that we have both required fields
        if (alert.getTicker() == null || alert.getTicker().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Ticker symbol is required for an alert."));
        }
        if (alert.getTargetPrice() == null || alert.getTargetPrice() <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Target price must be a positive number."));
        }

        alert.setTicker(alert.getTicker().trim().toUpperCase());
        PriceAlert saved = priceAlertRepository.save(alert);
        return ResponseEntity.ok(saved);
    }

    // DELETE /api/alerts/{id}
    // Deletes a price alert by its database ID
    @DeleteMapping("/alerts/{id}")
    public ResponseEntity<?> removeAlert(@PathVariable Long id) {
        if (!priceAlertRepository.existsById(id)) {
            return ResponseEntity.status(404).body(Map.of("error", "Alert not found."));
        }
        priceAlertRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Alert deleted."));
    }
}
