# Stock Price Tracker — Java Student Portfolio Project

> **Note:** This is a student portfolio project built to learn Java Spring Boot, REST APIs, JPA/Hibernate, and frontend JavaScript. It is not production-ready.

A full-stack real-time stock price tracker. The Spring Boot backend fetches live data from the Alpha Vantage API, persists a user watchlist and price alerts in MySQL, and serves a vanilla JS dashboard frontend.

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Backend Framework | Spring Boot 3.2 |
| Build Tool | Apache Maven |
| ORM | Spring Data JPA / Hibernate |
| Database | MySQL 8.x |
| Stock Data API | Alpha Vantage (free tier) |
| Frontend | HTML5, CSS3, Vanilla JavaScript (ES6 Fetch API) |
| Charting | Chart.js 4.x (CDN) |

---

## Features

- **Stock search** by ticker symbol (AAPL, TSLA, MSFT, etc.)
- **Live quote display** — current price, % change, day high/low, open, prev close, volume
- **7-day price history chart** using Chart.js line chart
- **Watchlist** — save/remove stocks, persisted in MySQL
- **Price alerts** — set a target price for any ticker, persisted in MySQL
- **Quick-search chips** for popular tickers
- **Simple error banner** with auto-dismiss

---

## Project Folder Structure

```
stock-tracker/
├── pom.xml                                          ← Maven build file & dependencies
├── README.md
└── src/
    └── main/
        ├── java/com/student/stocktracker/
        │   ├── StockTrackerApplication.java         ← Main entry point (@SpringBootApplication)
        │   ├── StockController.java                 ← REST endpoints (/api/stocks, /api/watchlist, /api/alerts)
        │   ├── StockService.java                    ← Alpha Vantage API integration logic
        │   ├── WatchlistStock.java                  ← JPA entity → "watchlist_stocks" table
        │   ├── WatchlistRepository.java             ← Spring Data JPA repo for WatchlistStock
        │   ├── PriceAlert.java                      ← JPA entity → "price_alerts" table
        │   └── PriceAlertRepository.java            ← Spring Data JPA repo for PriceAlert
        └── resources/
            ├── application.properties               ← DB credentials, API key, server config
            └── static/                              ← Served as static files by Spring Boot
                ├── index.html                       ← The entire UI (single-page)
                ├── style.css                        ← All CSS styles (no Bootstrap/Tailwind)
                └── app.js                           ← All JavaScript (Fetch API calls, Chart.js)
```

---

## How to Run the Project

### 1. Prerequisites

Make sure you have these installed:
- **JDK 17** — [Download here](https://www.oracle.com/java/technologies/downloads/#java17)
- **Apache Maven** — [Download here](https://maven.apache.org/download.cgi)
- **MySQL Server 8.x** — running locally
- **Alpha Vantage free API key** — [Get one here](https://www.alphavantage.co/support/#api-key) (free, takes 30 seconds)

### 2. Create the MySQL Database

Log into MySQL and run:

```sql
CREATE DATABASE stock_tracker_db;
```

> Hibernate will automatically create the `watchlist_stocks` and `price_alerts` tables when you first start the app (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Configure the Application

Open `src/main/resources/application.properties` and update these values:

```properties
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
alphavantage.api.key=YOUR_ALPHA_VANTAGE_API_KEY
```

> ⚠️ **API Rate Limit:** The Alpha Vantage **free tier allows only 25 requests per day and 5 per minute**. If you get a rate limit error, wait 1 minute and try again.

### 4. Build and Run

Open a terminal in the project root folder and run:

```bash
# Clean build and download all dependencies
mvn clean package

# Start the Spring Boot server (Tomcat on port 8080)
mvn spring-boot:run
```

### 5. Open the App

Go to: **[http://localhost:8080](http://localhost:8080)**

---

## REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/stocks/{ticker}` | Get live quote for a ticker |
| `GET` | `/api/stocks/{ticker}/history` | Get last 7-day price history |
| `GET` | `/api/watchlist` | Get all watchlist stocks |
| `POST` | `/api/watchlist?ticker=AAPL` | Add a stock to watchlist |
| `DELETE` | `/api/watchlist/{id}` | Remove a stock from watchlist |
| `GET` | `/api/alerts` | Get all price alerts |
| `POST` | `/api/alerts` | Create a price alert (JSON body) |
| `DELETE` | `/api/alerts/{id}` | Delete a price alert |

---

## Known Limitations (Student Project)

- No user authentication — everyone shares the same watchlist/alerts
- Price alerts are stored but not actively checked against live prices (no background scheduler)
- Alpha Vantage free tier: 25 requests/day max — rate limit errors will show if exceeded
- The `demo` API key only returns data for IBM; replace with your own key for other stocks

---

## Resume Information

### One-Line Tech Stack Summary
> Java 17 | Spring Boot 3 | MySQL 8 | Spring Data JPA/Hibernate | Alpha Vantage REST API | HTML5/CSS3/JavaScript ES6 | Chart.js | Maven

### Resume Project Description (1–2 sentences)
> Developed a full-stack real-time stock price tracker using Java Spring Boot 3 with a RESTful backend that integrates the Alpha Vantage API for live market data, persisting user watchlists and price alerts in MySQL via Spring Data JPA. Built a responsive single-page dashboard frontend in vanilla HTML, CSS, and JavaScript with a Chart.js 7-day price history chart, consuming all data through the Fetch API.
