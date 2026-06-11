package com.student.stocktracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// This is the main entry point for the Spring Boot application.
// @SpringBootApplication is a shortcut annotation that enables:
//   - @Configuration (allow bean registration)
//   - @EnableAutoConfiguration (auto-detect Spring features based on classpath)
//   - @ComponentScan (scan for controllers, services, repos in this package)
@SpringBootApplication
public class StockTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(StockTrackerApplication.class, args);

        System.out.println("-----------------------------------------------------");
        System.out.println("  Stock Price Tracker backend is running!");
        System.out.println("  Open http://localhost:8080 in your browser.");
        System.out.println("  Remember: Alpha Vantage free tier = 25 requests/day");
        System.out.println("-----------------------------------------------------");
    }
}
