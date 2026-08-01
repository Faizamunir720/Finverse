package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.PortfolioSnapshotDao;
import com.mycompany.finverse.dao.TransactionDao;
import com.mycompany.finverse.exception.FinverseException;
import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.TransactionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RiskAnalyticsService {
    private final TradingService tradingService = new TradingService();
    private final PortfolioSnapshotDao snapshotDao = new PortfolioSnapshotDao();
    private final TransactionDao transactionDao = new TransactionDao();

    public Map<LocalDateTime, BigDecimal> getPortfolioValueHistory(Trader trader)
            throws FinverseException {
        try {
            Map<LocalDateTime, BigDecimal> history = snapshotDao.history(trader.getId(), 100);
            if (history.isEmpty()) {
                history = new LinkedHashMap<>();
                history.put(LocalDateTime.now(), tradingService.portfolioValue(trader));
            }
            return history;
        } catch (Exception e) {
            throw new FinverseException("Could not load portfolio history", e);
        }
    }

    /** Holding market value as % of (cash + holdings). */
    public Map<String, Double> getAllocationBreakdown(Trader trader) throws FinverseException {
        BigDecimal total = tradingService.portfolioValue(trader);
        Map<String, Double> map = new LinkedHashMap<>();
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return map;
        }
        double cashPct = trader.getBalance()
                .multiply(BigDecimal.valueOf(100))
                .divide(total, 2, RoundingMode.HALF_UP)
                .doubleValue();
        map.put("CASH", cashPct);
        for (Holding h : tradingService.holdings(trader.getId())) {
            double pct = h.marketValue()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(total, 2, RoundingMode.HALF_UP)
                    .doubleValue();
            map.put(h.getSymbol(), pct);
        }
        return map;
    }

    /**
     * Concentration risk = % of invested equity in the single largest holding.
     * Cash is excluded from the denominator so dumping cash cannot "diversify."
     * Returns 0–100 (0 if no holdings).
     */
    public double getConcentrationRisk(Trader trader) throws FinverseException {
        BigDecimal equity = BigDecimal.ZERO;
        BigDecimal largest = BigDecimal.ZERO;
        for (Holding h : tradingService.holdings(trader.getId())) {
            BigDecimal mv = h.marketValue();
            equity = equity.add(mv);
            if (mv.compareTo(largest) > 0) {
                largest = mv;
            }
        }
        if (equity.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        return largest.multiply(BigDecimal.valueOf(100))
                .divide(equity, 2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public String getConcentrationLabel(Trader trader) throws FinverseException {
        BigDecimal total = tradingService.portfolioValue(trader);
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return "No holdings yet";
        }
        Holding largest = null;
        for (Holding h : tradingService.holdings(trader.getId())) {
            if (largest == null || h.marketValue().compareTo(largest.marketValue()) > 0) {
                largest = h;
            }
        }
        if (largest == null) {
            return "Cash only — no equity concentration";
        }
        double pct = getConcentrationRisk(trader);
        return String.format("%.0f%% of invested equity in %s", pct, largest.getSymbol());
    }

    public record TradeStats(int totalTrades, int buys, int sells, BigDecimal totalPnLApprox) {}

    public TradeStats getTradeStats(Trader trader) throws FinverseException {
        try {
            int buys = transactionDao.countByUserAndTypes(trader.getId(), TransactionType.BUY);
            int sells = transactionDao.countByUserAndTypes(trader.getId(), TransactionType.SELL);
            BigDecimal pnl = BigDecimal.ZERO;
            for (Holding h : tradingService.holdings(trader.getId())) {
                pnl = pnl.add(h.unrealizedPnL());
            }
            return new TradeStats(buys + sells, buys, sells, pnl);
        } catch (Exception e) {
            throw new FinverseException(e.getMessage(), e);
        }
    }
}
