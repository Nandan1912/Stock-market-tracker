// ============================================================
// app.js - Frontend JavaScript for the Stock Price Tracker
// Uses the Fetch API to call our Spring Boot REST endpoints.
// No jQuery or React -- just plain ES6 JavaScript!
// ============================================================

// Base URL for all our API calls -- points to the Spring Boot backend
const API_BASE_URL = "/api";

// Global variables
let currentSearchTicker = "";  // ticker symbol that was last searched
let chartInstance = null;       // holds the Chart.js chart object so we can destroy + redraw it

// This runs automatically when the page finishes loading
window.onload = function() {
    loadWatchlist();
    loadPriceAlerts();
};

// ============================================================
// SEARCH FUNCTIONS
// ============================================================

// Called when the user clicks "Search" or presses Enter
// This calls the GET /api/stocks/{ticker} endpoint
function searchStockData() {
    const input = document.getElementById("tickerInput");
    const ticker = input.value.trim().toUpperCase();

    if (!ticker) {
        showError("Please enter a ticker symbol before searching (e.g. AAPL, TSLA).");
        return;
    }

    // Clear any old error messages
    showError(null);

    // Disable the button to prevent double-clicks while loading
    const btn = document.getElementById("searchBtn");
    btn.disabled = true;
    btn.textContent = "Loading...";

    // This calls the API to get stock info from our Spring Boot backend
    fetch(`${API_BASE_URL}/stocks/${ticker}`)
        .then(response => {
            if (!response.ok) {
                // Try to parse error message from the JSON body
                return response.json().then(err => {
                    throw new Error(err.error || "Failed to fetch stock data.");
                });
            }
            return response.json();
        })
        .then(stockData => {
            // Fill in all the stock detail fields with data from the API response
            document.getElementById("detailTicker").innerText = stockData.ticker || ticker;
            document.getElementById("detailPrice").innerText = "$" + formatPrice(stockData.price);
            document.getElementById("detailChange").innerText = "$" + formatPrice(stockData.change);
            document.getElementById("detailHigh").innerText = "$" + formatPrice(stockData.high);
            document.getElementById("detailLow").innerText = "$" + formatPrice(stockData.low);
            document.getElementById("detailOpen").innerText = "$" + formatPrice(stockData.open);
            document.getElementById("detailPrevClose").innerText = "$" + formatPrice(stockData.prevClose);
            document.getElementById("detailVolume").innerText = formatVolume(stockData.volume);

            // Update the % change tag and color it green or red
            const changeTag = document.getElementById("detailChangeTag");
            const changePercent = stockData.changePercent || "0.00%";
            changeTag.innerText = changePercent;

            // If the change is negative, use red color class; otherwise green
            if (changePercent.startsWith("-")) {
                changeTag.className = "change-tag negative";
                document.getElementById("detailChange").style.color = "#c62828";
            } else {
                changeTag.className = "change-tag";
                document.getElementById("detailChange").style.color = "#2e7d32";
            }

            // Show the details card (it's hidden by default)
            document.getElementById("stockDetailsCard").style.display = "block";

            // Save the ticker so the "Add to Watchlist" button knows what to add
            currentSearchTicker = stockData.ticker || ticker;

            // Also auto-load the price history chart for this ticker
            loadHistoryChart(currentSearchTicker);
        })
        .catch(err => {
            showError("Search failed: " + err.message);
            document.getElementById("stockDetailsCard").style.display = "none";
        })
        .finally(() => {
            // Always re-enable the button when done (success or error)
            btn.disabled = false;
            btn.textContent = "Search";
        });
}

// Called by the quick-search ticker chip buttons (AAPL, TSLA, etc.)
function quickSearch(ticker) {
    document.getElementById("tickerInput").value = ticker;
    searchStockData();
}

// ============================================================
// WATCHLIST FUNCTIONS (reads/writes to MySQL via Spring Boot API)
// ============================================================

// Load all watchlist stocks from the database and display them in the list
function loadWatchlist() {
    fetch(`${API_BASE_URL}/watchlist`)
        .then(response => response.json())
        .then(data => {
            const container = document.getElementById("watchlistContainer");
            container.innerHTML = ""; // clear the old list first

            if (data.length === 0) {
                container.innerHTML = `<li class="loading-text">Watchlist is empty. Search a stock and add it!</li>`;
                return;
            }

            // Loop through each watchlist item and add it to the list
            data.forEach(item => {
                const li = document.createElement("li");
                // Each row shows the ticker + a delete button
                li.innerHTML = `
                    <span><strong>${item.ticker}</strong></span>
                    <button class="btn-danger-small" onclick="deleteFromWatchlist(${item.id})">Remove</button>
                `;
                container.appendChild(li);
            });
        })
        .catch(err => {
            showError("Could not load watchlist: " + err.message);
        });
}

// Add the currently searched stock to the watchlist database
function addCurrentToWatchlist() {
    if (!currentSearchTicker) {
        showError("Please search for a stock first before adding to watchlist.");
        return;
    }

    // Send POST request to Spring Boot with the ticker as a query param
    fetch(`${API_BASE_URL}/watchlist?ticker=${currentSearchTicker}`, {
        method: "POST"
    })
    .then(response => {
        if (!response.ok) {
            return response.json().then(err => { throw new Error(err.error || "Could not add to watchlist."); });
        }
        return response.json();
    })
    .then(() => {
        // Refresh the list so the new stock shows up
        loadWatchlist();
    })
    .catch(err => {
        showError("Watchlist error: " + err.message);
    });
}

// Remove a stock from the watchlist by its database row ID
function deleteFromWatchlist(id) {
    fetch(`${API_BASE_URL}/watchlist/${id}`, {
        method: "DELETE"
    })
    .then(response => {
        if (!response.ok) {
            throw new Error("Failed to remove stock from watchlist.");
        }
        // Reload the list after deletion
        loadWatchlist();
    })
    .catch(err => {
        showError("Could not remove from watchlist: " + err.message);
    });
}

// ============================================================
// PRICE ALERT FUNCTIONS (reads/writes to MySQL via Spring Boot API)
// ============================================================

// Load all saved price alerts from the database
function loadPriceAlerts() {
    fetch(`${API_BASE_URL}/alerts`)
        .then(response => response.json())
        .then(data => {
            const list = document.getElementById("alertsList");
            list.innerHTML = "";

            if (data.length === 0) {
                list.innerHTML = `<li class="loading-text">No alerts set yet.</li>`;
                return;
            }

            data.forEach(alert => {
                const li = document.createElement("li");
                li.innerHTML = `
                    <span><strong>${alert.ticker}</strong> &rarr; alert at $${formatPrice(alert.targetPrice)}</span>
                    <button class="btn-danger-small" onclick="deleteAlert(${alert.id})">Delete</button>
                `;
                list.appendChild(li);
            });
        })
        .catch(err => {
            showError("Could not load alerts: " + err.message);
        });
}

// Handle the alert creation form submission
function createNewAlert(event) {
    // Prevent the form from doing a page reload
    event.preventDefault();

    const tickerInput = document.getElementById("alertTicker");
    const priceInput = document.getElementById("alertPrice");

    // Build the JSON payload that the Spring Boot endpoint expects
    const payload = {
        ticker: tickerInput.value.trim().toUpperCase(),
        targetPrice: parseFloat(priceInput.value)
    };

    // POST the alert to Spring Boot -- it will save it in MySQL
    fetch(`${API_BASE_URL}/alerts`, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(payload)
    })
    .then(response => {
        if (!response.ok) {
            return response.json().then(err => { throw new Error(err.error || "Could not save alert."); });
        }
        return response.json();
    })
    .then(() => {
        // Clear the form inputs after successful save
        tickerInput.value = "";
        priceInput.value = "";
        // Reload the alerts list
        loadPriceAlerts();
    })
    .catch(err => {
        showError("Alert error: " + err.message);
    });
}

// Delete an alert by its database ID
function deleteAlert(id) {
    fetch(`${API_BASE_URL}/alerts/${id}`, {
        method: "DELETE"
    })
    .then(response => {
        if (!response.ok) {
            throw new Error("Failed to delete alert.");
        }
        loadPriceAlerts();
    })
    .catch(err => {
        showError("Could not delete alert: " + err.message);
    });
}

// ============================================================
// CHART.JS HISTORY CHART
// ============================================================

// Fetches 7-day price history from Spring Boot and draws a line chart using Chart.js
function loadHistoryChart(ticker) {
    const labelElem = document.getElementById("chartTickerLabel");
    labelElem.innerText = `Loading price history for ${ticker}...`;

    // Call the GET /api/stocks/{ticker}/history endpoint
    fetch(`${API_BASE_URL}/stocks/${ticker}/history`)
        .then(response => {
            if (!response.ok) {
                return response.json().then(err => { throw new Error(err.error || "Failed to load chart history."); });
            }
            return response.json();
        })
        .then(chartData => {
            labelElem.innerText = `Showing last ${chartData.dates.length} trading days for ${ticker}`;

            const ctx = document.getElementById("historyChart").getContext("2d");

            // If a chart is already drawn, destroy it before drawing a new one.
            // Without this, old chart data stays visible and the charts overlap.
            if (chartInstance) {
                chartInstance.destroy();
            }

            // Draw a simple line chart with Chart.js
            chartInstance = new Chart(ctx, {
                type: "line",
                data: {
                    labels: chartData.dates,  // x-axis: date strings
                    datasets: [{
                        label: `${ticker} Close Price (USD)`,
                        data: chartData.prices, // y-axis: closing prices
                        borderColor: "#328cc1",
                        backgroundColor: "rgba(50, 140, 193, 0.08)",
                        borderWidth: 2,
                        pointBackgroundColor: "#0b3c5d",
                        pointRadius: 4,
                        pointHoverRadius: 6,
                        tension: 0.3, // slight curve on the line
                        fill: true
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: {
                            display: true,
                            labels: {
                                font: { family: "Inter, Arial, sans-serif", size: 13 },
                                color: "#333"
                            }
                        },
                        tooltip: {
                            callbacks: {
                                // Show "$" prefix on tooltip values
                                label: function(context) {
                                    return " $" + context.parsed.y.toFixed(2);
                                }
                            }
                        }
                    },
                    scales: {
                        y: {
                            beginAtZero: false,
                            grid: { color: "#e8ecf0" },
                            ticks: {
                                callback: function(value) { return "$" + value.toFixed(0); },
                                font: { family: "Inter, Arial, sans-serif" }
                            }
                        },
                        x: {
                            grid: { display: false },
                            ticks: { font: { family: "Inter, Arial, sans-serif" } }
                        }
                    }
                }
            });
        })
        .catch(err => {
            labelElem.innerText = `Could not load chart history. ${err.message}`;
            showError("Chart error: " + err.message);
        });
}

// ============================================================
// UTILITY / HELPER FUNCTIONS
// ============================================================

// Format a number to 2 decimal places safely
function formatPrice(value) {
    if (value === undefined || value === null) return "0.00";
    return parseFloat(value).toFixed(2);
}

// Format large volume numbers with commas (e.g. 1000000 -> "1,000,000")
function formatVolume(value) {
    if (!value) return "--";
    return parseInt(value).toLocaleString();
}

// Show an error banner at the top of the page.
// Pass null or empty string to hide it.
function showError(message) {
    const errDiv = document.getElementById("errorAlert");
    const errMsg = document.getElementById("errorMessage");

    if (!message) {
        errDiv.style.display = "none";
    } else {
        errMsg.innerText = message;
        errDiv.style.display = "flex";

        // Auto-hide after 8 seconds so it doesn't clutter the page forever
        setTimeout(() => { errDiv.style.display = "none"; }, 8000);
    }
}

// Called by the X button on the error banner to dismiss it manually
function closeError() {
    showError(null);
}
