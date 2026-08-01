package com.mycompany.finverse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class NewsEvent {
    private long id;
    private Long stockId;
    private String symbol;
    private String headline;
    private BigDecimal priceImpact;
    private LocalDateTime createdAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public Long getStockId() { return stockId; }
    public void setStockId(Long stockId) { this.stockId = stockId; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public BigDecimal getPriceImpact() { return priceImpact; }
    public void setPriceImpact(BigDecimal priceImpact) { this.priceImpact = priceImpact; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
