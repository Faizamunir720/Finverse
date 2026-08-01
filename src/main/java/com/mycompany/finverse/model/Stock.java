package com.mycompany.finverse.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Stock {
    private long id;
    private String symbol;
    private String name;
    private BigDecimal currentPrice;
    private MarketMode mode = MarketMode.SIMULATED;
    private BigDecimal dividendYield = BigDecimal.ZERO; // annualized fraction, e.g. 0.02
    private BigDecimal dayHigh;
    private BigDecimal dayLow;
    private BigDecimal pendingNewsImpact = BigDecimal.ZERO;

    public Stock() {}

    public Stock(String symbol, String name, BigDecimal currentPrice, MarketMode mode) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.mode = mode;
        this.dayHigh = currentPrice;
        this.dayLow = currentPrice;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public synchronized BigDecimal getCurrentPrice() { return currentPrice; }
    public synchronized void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public MarketMode getMode() { return mode; }
    public void setMode(MarketMode mode) { this.mode = mode; }
    public BigDecimal getDividendYield() { return dividendYield; }
    public void setDividendYield(BigDecimal dividendYield) { this.dividendYield = dividendYield; }
    public BigDecimal getDayHigh() { return dayHigh; }
    public void setDayHigh(BigDecimal dayHigh) { this.dayHigh = dayHigh; }
    public BigDecimal getDayLow() { return dayLow; }
    public void setDayLow(BigDecimal dayLow) { this.dayLow = dayLow; }
    public BigDecimal getPendingNewsImpact() { return pendingNewsImpact; }
    public void setPendingNewsImpact(BigDecimal pendingNewsImpact) { this.pendingNewsImpact = pendingNewsImpact; }

    public synchronized BigDecimal buyPrice() {
        return currentPrice.multiply(new BigDecimal("1.001")).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public synchronized BigDecimal sellPrice() {
        return currentPrice.multiply(new BigDecimal("0.999")).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Stock s)) return false;
        return Objects.equals(symbol, s.symbol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(symbol == null ? null : symbol.toUpperCase());
    }
}
