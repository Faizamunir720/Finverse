package com.mycompany.finverse.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class OptionContract {
    private long id;
    private long userId;
    private long stockId;
    private String symbol;
    private OptionType optionType;
    private BigDecimal strikePrice;
    private int contracts;
    private BigDecimal premiumPaid;
    private LocalDate expiryDate;
    private boolean settled;
    private BigDecimal payout;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public long getStockId() { return stockId; }
    public void setStockId(long stockId) { this.stockId = stockId; }
    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public OptionType getOptionType() { return optionType; }
    public void setOptionType(OptionType optionType) { this.optionType = optionType; }
    public BigDecimal getStrikePrice() { return strikePrice; }
    public void setStrikePrice(BigDecimal strikePrice) { this.strikePrice = strikePrice; }
    public int getContracts() { return contracts; }
    public void setContracts(int contracts) { this.contracts = contracts; }
    public BigDecimal getPremiumPaid() { return premiumPaid; }
    public void setPremiumPaid(BigDecimal premiumPaid) { this.premiumPaid = premiumPaid; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public boolean isSettled() { return settled; }
    public void setSettled(boolean settled) { this.settled = settled; }
    public BigDecimal getPayout() { return payout; }
    public void setPayout(BigDecimal payout) { this.payout = payout; }
}
