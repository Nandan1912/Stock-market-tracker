package com.student.stocktracker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// This service class does all the actual work of calling the Alpha Vantage API
// and formatting the response data so our controller can send it to the frontend.
// The @Service annotation tells Spring to manage this class as a "bean" (singleton object).
@Service
public class StockService {

    // This reads the "alphavantage.api.key" value from application.properties
    @Value("${alphavantage.api.key}")
    private String apiKey;

    @Value("${alphavantage.api.base-url}")
    private String baseUrl;

    // RestTemplate is Spring's simple HTTP client -- we use it to call external APIs
    // NOTE: In a production app you'd configure this as a Spring Bean, but for a
    //       student project creating it here is fine.
    private final RestTemplate restTemplate = new RestTemplate();

    // ---------------------------------------------------------------------------
    // GET CURRENT STOCK QUOTE
    // Calls the Alpha Vantage GLOBAL_QUOTE endpoint and returns a clean Map
    // that the controller can send back as JSON to our JavaScript frontend.
    // ---------------------------------------------------------------------------
    public Map<String, Object> getStockQuote(String ticker) {
        // Build the URL for the Alpha Vantage API request
        // IMPORTANT: Free tier allows only 25 requests per day and 5 per minute!
        String url = baseUrl + "?function=GLOBAL_QUOTE&symbol=" + ticker + "&apikey=" + apiKey;

        try {
            // This makes the actual HTTP GET request and parses the JSON response into a Map
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            // Log the raw response to the console -- helpful for debugging
            System.out.println("[StockService] Alpha Vantage raw response for " + ticker + ": " + response);

            if (response == null) {
                throw new RuntimeException("No response received from Alpha Vantage API.");
            }

            // Check for API-level error message (e.g. invalid ticker symbol)
            if (response.containsKey("Error Message")) {
                throw new RuntimeException("Invalid stock symbol or API error: " + response.get("Error Message"));
            }

            // Check for rate limit note -- happens when you exceed 5 requests/min or 25/day
            if (response.containsKey("Note")) {
                throw new RuntimeException("Alpha Vantage rate limit hit. Wait 1 minute and try again. Free tier = 25 requests/day.");
            }

            // Check for Information message (also a rate limit indicator sometimes)
            if (response.containsKey("Information")) {
                throw new RuntimeException("Alpha Vantage API limit reached: " + response.get("Information"));
            }

            // Get the nested "Global Quote" object from the response
            Map<String, String> rawQuote = (Map<String, String>) response.get("Global Quote");

            if (rawQuote == null || rawQuote.isEmpty()) {
                throw new RuntimeException("Stock data not found. Check if the ticker symbol is valid (e.g. AAPL, TSLA).");
            }

            // Build a simpler, cleaner Map to send back as JSON to the JavaScript frontend.
            // We rename the Alpha Vantage field names to shorter, cleaner names.
            Map<String, Object> stockData = new HashMap<>();
            stockData.put("ticker",        rawQuote.get("01. symbol"));
            stockData.put("price",         parseDouble(rawQuote.get("05. price")));
            stockData.put("changePercent", rawQuote.get("10. change percent"));
            stockData.put("change",        parseDouble(rawQuote.get("09. change")));
            stockData.put("high",          parseDouble(rawQuote.get("03. high")));
            stockData.put("low",           parseDouble(rawQuote.get("04. low")));
            stockData.put("open",          parseDouble(rawQuote.get("02. open")));
            stockData.put("prevClose",     parseDouble(rawQuote.get("08. previous close")));
            stockData.put("volume",        rawQuote.get("06. volume"));

            return stockData;

        } catch (RuntimeException e) {
            // Re-throw runtime exceptions (our custom error messages)
            throw e;
        } catch (Exception e) {
            System.err.println("[StockService] Unexpected error fetching quote: " + e.getMessage());
            throw new RuntimeException("Failed to fetch stock data for " + ticker + ". Please try again.");
        }
    }

    // ---------------------------------------------------------------------------
    // GET HISTORICAL PRICE DATA (for the Chart.js chart)
    // Calls the TIME_SERIES_DAILY endpoint and returns the last 7 trading days.
    // ---------------------------------------------------------------------------
    public Map<String, Object> getStockHistory(String ticker) {
        // outputsize=compact returns the last 100 data points -- enough for our 7 day chart
        String url = baseUrl + "?function=TIME_SERIES_DAILY&symbol=" + ticker + "&outputsize=compact&apikey=" + apiKey;

        try {
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            System.out.println("[StockService] Alpha Vantage history response received for " + ticker);

            if (response == null) {
                throw new RuntimeException("No history data received from Alpha Vantage.");
            }

            if (response.containsKey("Error Message")) {
                throw new RuntimeException("Invalid ticker for history: " + response.get("Error Message"));
            }

            if (response.containsKey("Note") || response.containsKey("Information")) {
                throw new RuntimeException("Alpha Vantage rate limit hit. Wait 1 minute and try again.");
            }

            // The daily time series data is in a nested map keyed by date strings like "2024-01-15"
            Map<String, Map<String, String>> timeSeries =
                    (Map<String, Map<String, String>>) response.get("Time Series (Daily)");

            if (timeSeries == null || timeSeries.isEmpty()) {
                throw new RuntimeException("No daily price history available for " + ticker);
            }

            // Alpha Vantage returns dates newest-first, so we take the first 7 keys
            // then reverse them so the chart shows oldest -> newest (left to right)
            List<String> dates = timeSeries.keySet().stream()
                    .limit(7)
                    .collect(Collectors.toList());
            Collections.reverse(dates);

            // Extract the closing price for each date
            List<Double> prices = new ArrayList<>();
            for (String date : dates) {
                Map<String, String> dayData = timeSeries.get(date);
                prices.add(parseDouble(dayData.get("4. close")));
            }

            // Build the result object -- matches what Chart.js expects in app.js
            Map<String, Object> priceResult = new HashMap<>();
            priceResult.put("dates", dates);
            priceResult.put("prices", prices);
            priceResult.put("ticker", ticker);

            return priceResult;

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            System.err.println("[StockService] Unexpected error fetching history: " + e.getMessage());
            throw new RuntimeException("Failed to fetch price history for " + ticker + ".");
        }
    }

    // ---------------------------------------------------------------------------
    // HELPER: safely parse a string to a double (avoids crashes on null/bad values)
    // ---------------------------------------------------------------------------
    private double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            System.err.println("[StockService] Could not parse number: " + value);
            return 0.0;
        }
    }
}
