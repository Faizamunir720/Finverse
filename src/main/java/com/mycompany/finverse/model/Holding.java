package com.mycompany.finverse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Holding {
    private long userId;
    private long stockId;
    private String symbol;
    private String stockName;
    private int quantity;
    private BigDecimal avgCost;
    private BigDecimal currentPrice;
    private LocalDateTime openedAt;
    private boolean survivedTenPctDrop;

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public long getStockId() { return stockId; }
    public void setStockId(long stockId) { this.stockId = stockId; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public String getStockName() { return stockName; }
    public void setStockName(String stockName) { this.stockName = stockName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getAvgCost() { return avgCost; }
    public void setAvgCost(BigDecimal avgCost) { this.avgCost = avgCost; }
    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public void setOpenedAt(LocalDateTime openedAt) { this.openedAt = openedAt; }
    public boolean isSurvivedTenPctDrop() { return survivedTenPctDrop; }
    public void setSurvivedTenPctDrop(boolean survivedTenPctDrop) { this.survivedTenPctDrop = survivedTenPctDrop; }

    public BigDecimal marketValue() {
        if (currentPrice == null) return BigDecimal.ZERO;
        return currentPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public BigDecimal unrealizedPnL() {
        if (currentPrice == null || avgCost == null) return BigDecimal.ZERO;
        return currentPrice.subtract(avgCost).multiply(BigDecimal.valueOf(quantity));
    }
}
