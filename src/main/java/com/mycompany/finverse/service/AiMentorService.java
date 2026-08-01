package com.mycompany.finverse.service;

import com.mycompany.finverse.exception.FinverseException;
import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.Transaction;
import com.mycompany.finverse.util.ConfigLoader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Local AI mentor via Ollama HTTP API — no paid keys.
 */
public class AiMentorService {
    private static final Logger log = LoggerFactory.getLogger(AiMentorService.class);
    private final TradingService tradingService = new TradingService();
    private final RiskAnalyticsService riskService = new RiskAnalyticsService();
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    public boolean isAvailable() {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create("http://localhost:11434/api/tags"))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            return resp.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    public String ask(Trader trader, String userQuestion) throws FinverseException {
        if (!isAvailable()) {
            throw new FinverseException(
                    "Ollama is not running.\n\n"
                            + "1. Install Ollama from https://ollama.com\n"
                            + "2. Run: ollama pull " + ConfigLoader.ollamaModel() + "\n"
                            + "3. Keep Ollama open, then try again.");
        }
        String context = buildPortfolioSummary(trader);
        String prompt = """
                You are Finverse Mentor, an educational paper-trading coach.
                Reply in plain English, under 150 words.
                Always end with: "Educational simulation only — not real financial advice."
                
                Portfolio context:
                %s
                
                Student question: %s
                """.formatted(context, userQuestion == null || userQuestion.isBlank()
                ? "What stands out about my portfolio?"
                : userQuestion);

        try {
            JSONObject body = new JSONObject();
            body.put("model", ConfigLoader.ollamaModel());
            body.put("prompt", prompt);
            body.put("stream", false);

            HttpRequest req = HttpRequest.newBuilder(URI.create(ConfigLoader.ollamaUrl()))
                    .timeout(Duration.ofSeconds(90))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                    .build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                throw new FinverseException("Ollama returned HTTP " + resp.statusCode());
            }
            JSONObject json = new JSONObject(resp.body());
            String answer = json.optString("response", "").trim();
            if (answer.isEmpty()) {
                throw new FinverseException("Empty response from Ollama.");
            }
            return answer;
        } catch (FinverseException e) {
            throw e;
        } catch (Exception e) {
            log.warn("AI mentor failed: {}", e.getMessage());
            throw new FinverseException("Could not reach Ollama: " + e.getMessage(), e);
        }
    }

    private String buildPortfolioSummary(Trader trader) throws FinverseException {
        List<Holding> holdings = tradingService.holdings(trader.getId());
        String holdingText = holdings.isEmpty() ? "none"
                : holdings.stream()
                .map(h -> h.getSymbol() + " x" + h.getQuantity()
                        + " @ $" + h.getCurrentPrice()
                        + " (avg $" + h.getAvgCost() + ")")
                .collect(Collectors.joining("; "));
        List<Transaction> recent = tradingService.history(trader.getId()).stream().limit(5).toList();
        String txText = recent.isEmpty() ? "none"
                : recent.stream()
                .map(t -> t.getType() + " $" + t.getAmount())
                .collect(Collectors.joining(", "));
        double concentration = riskService.getConcentrationRisk(trader);
        BigDecimal portfolio = tradingService.portfolioValue(trader);
        return "Cash: $" + trader.getBalance()
                + "; Portfolio total: $" + portfolio
                + "; Holdings: " + holdingText
                + "; Concentration risk: " + concentration + "%"
                + "; Recent txs: " + txText;
    }
}
