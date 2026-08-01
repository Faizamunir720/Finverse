package com.mycompany.finverse.service;

import com.mycompany.finverse.util.ConfigLoader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fetches live quotes from Yahoo Finance (unofficial, best-effort).
 * Falls back silently so the simulator never breaks.
 */
public class MarketDataService {
    private static final Logger log = LoggerFactory.getLogger(MarketDataService.class);
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();

    public Optional<BigDecimal> fetchLivePrice(String symbol) {
        try {
            String url = ConfigLoader.yahooBase() + symbol.toUpperCase() + "?interval=1d&range=1d";
            HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(6))
                    .header("User-Agent", "Finverse/2.0")
                    .GET()
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                log.warn("Yahoo HTTP {} for {}", resp.statusCode(), symbol);
                return Optional.empty();
            }
            JSONObject root = new JSONObject(resp.body());
            JSONObject result = root.getJSONObject("chart")
                    .getJSONArray("result").getJSONObject(0);
            JSONObject meta = result.getJSONObject("meta");
            if (meta.has("regularMarketPrice")) {
                double price = meta.getDouble("regularMarketPrice");
                return Optional.of(BigDecimal.valueOf(price).setScale(2, RoundingMode.HALF_UP));
            }
            // fallback: last close from indicators
            JSONArray closes = result.getJSONObject("indicators")
                    .getJSONArray("quote").getJSONObject(0)
                    .getJSONArray("close");
            for (int i = closes.length() - 1; i >= 0; i--) {
                if (!closes.isNull(i)) {
                    return Optional.of(BigDecimal.valueOf(closes.getDouble(i))
                            .setScale(2, RoundingMode.HALF_UP));
                }
            }
        } catch (Exception e) {
            log.warn("Live price fetch failed for {}: {}", symbol, e.getMessage());
        }
        return Optional.empty();
    }
}
