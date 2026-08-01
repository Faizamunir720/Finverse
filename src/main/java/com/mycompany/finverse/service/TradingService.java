package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.HoldingDao;
import com.mycompany.finverse.dao.PortfolioSnapshotDao;
import com.mycompany.finverse.dao.StockDao;
import com.mycompany.finverse.dao.TransactionDao;
import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.exception.FinverseException;
import com.mycompany.finverse.exception.InsufficientFundsException;
import com.mycompany.finverse.exception.StockNotFoundException;
import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.Person;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.Transaction;
import com.mycompany.finverse.model.TransactionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradingService {
    private static final Logger log = LoggerFactory.getLogger(TradingService.class);
    private final UserDao userDao = new UserDao();
    private final StockDao stockDao = new StockDao();
    private final HoldingDao holdingDao = new HoldingDao();
    private final TransactionDao transactionDao = new TransactionDao();
    private final PortfolioSnapshotDao snapshotDao = new PortfolioSnapshotDao();
    private final GamificationService gamification = new GamificationService();
    private final BadgeCheckService badges = new BadgeCheckService();
    private final QuestService quests = new QuestService();
    private final com.mycompany.finverse.dao.GamificationDao gamificationDao = new com.mycompany.finverse.dao.GamificationDao();

    public Trader refreshTrader(long userId) throws FinverseException {
        try {
            Person p = userDao.findById(userId)
                    .orElseThrow(() -> new FinverseException("User not found"));
            if (!(p instanceof Trader t)) throw new FinverseException("Not a trader account");
            return t;
        } catch (SQLException e) {
            throw new FinverseException(e.getMessage(), e);
        }
    }

    public synchronized void deposit(Trader trader, BigDecimal amount) throws FinverseException {
        requirePositive(amount);
        try {
            BigDecimal bal = trader.getBalance().add(amount);
            trader.setBalance(bal);
            userDao.updateBalance(trader.getId(), bal);
            record(trader, TransactionType.DEPOSIT, null, null, amount, bal);
            snapshot(trader);
            log.info("Deposit {} for {}", amount, trader.getAccountNo());
        } catch (SQLException e) {
            throw new FinverseException("Deposit failed", e);
        }
    }

    public synchronized void withdraw(Trader trader, BigDecimal amount) throws FinverseException {
        requirePositive(amount);
        if (trader.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("Insufficient balance.");
        }
        try {
            BigDecimal bal = trader.getBalance().subtract(amount);
            trader.setBalance(bal);
            userDao.updateBalance(trader.getId(), bal);
            record(trader, TransactionType.WITHDRAW, null, null, amount, bal);
            snapshot(trader);
        } catch (SQLException e) {
            throw new FinverseException("Withdraw failed", e);
        }
    }

    public synchronized void transfer(Trader from, String toAccountNo, BigDecimal amount)
            throws FinverseException {
        requirePositive(amount);
        try {
            Person dest = userDao.findByAccountNo(toAccountNo)
                    .orElseThrow(() -> new FinverseException("Recipient not found."));
            if (!(dest instanceof Trader to)) {
                throw new FinverseException("Recipient must be a trader account.");
            }
            if (to.getId() == from.getId()) {
                throw new FinverseException("Cannot transfer to yourself.");
            }
            withdraw(from, amount);
            deposit(to, amount);
            // withdraw/deposit already logged; add transfer markers
            record(from, TransactionType.TRANSFER, null, null, amount.negate(), from.getBalance());
        } catch (SQLException e) {
            throw new FinverseException("Transfer failed", e);
        }
    }

    public synchronized void buyStock(Trader trader, String symbol, int qty) throws FinverseException {
        buyStock(trader, symbol, qty, false);
    }

    /** Guided Vault lessons may practice-buy even when the tape is closed. */
    public synchronized void buyStock(Trader trader, String symbol, int qty, boolean guided)
            throws FinverseException {
        if (qty <= 0) throw new FinverseException("Quantity must be positive.");
        if (!guided && !MarketHoursService.getInstance().isOpen()) {
            throw new FinverseException(MarketHoursService.getInstance().statusMessage());
        }
        try {
            Stock stock = stockDao.findBySymbol(symbol)
                    .orElseThrow(() -> new StockNotFoundException("Stock not found: " + symbol));
            BigDecimal price = ExecutionCostService.buyPrice(stock);
            BigDecimal cost = price.multiply(BigDecimal.valueOf(qty));
            BigDecimal commission = ExecutionCostService.commission(cost);
            if (trader.getBalance().compareTo(cost.add(commission)) < 0) {
                throw new InsufficientFundsException("Insufficient balance to buy.");
            }
            BigDecimal bal = trader.getBalance().subtract(cost).subtract(commission);
            trader.setBalance(bal);
            userDao.updateBalance(trader.getId(), bal);

            Optional<Holding> existing = holdingDao.find(trader.getId(), stock.getId());
            if (existing.isEmpty()) {
                holdingDao.upsert(trader.getId(), stock.getId(), qty, price);
            } else {
                Holding h = existing.get();
                int newQty = h.getQuantity() + qty;
                BigDecimal newAvg = h.getAvgCost().multiply(BigDecimal.valueOf(h.getQuantity()))
                        .add(cost)
                        .divide(BigDecimal.valueOf(newQty), 2, RoundingMode.HALF_UP);
                holdingDao.upsert(trader.getId(), stock.getId(), newQty, newAvg);
            }
            record(trader, TransactionType.BUY, stock.getId(), qty, cost, bal);
            record(trader, TransactionType.COMMISSION, stock.getId(), qty, commission.negate(), bal);
            snapshot(trader);
            int holdings = holdingDao.findByUser(trader.getId()).size();
            gamification.awardXp(trader, holdings >= 5 ? 25 : 10, "Stock purchase");
            badges.afterTrade(trader, holdings); quests.checkQuestCompletion(trader, "BUY", holdings);
            if (holdings >= 5) quests.checkQuestCompletion(trader, "DIVERSIFY", holdings);
        } catch (SQLException e) {
            throw new FinverseException("Buy failed", e);
        }
    }

    public synchronized void sellStock(Trader trader, String symbol, int qty) throws FinverseException {
        if (qty <= 0) throw new FinverseException("Quantity must be positive.");
        if (!MarketHoursService.getInstance().isOpen()) throw new FinverseException(MarketHoursService.getInstance().statusMessage());
        try {
            Stock stock = stockDao.findBySymbol(symbol)
                    .orElseThrow(() -> new StockNotFoundException("Stock not found: " + symbol));
            Holding h = holdingDao.find(trader.getId(), stock.getId())
                    .orElseThrow(() -> new FinverseException("You do not own this stock."));
            if (h.getQuantity() < qty) {
                throw new FinverseException("Not enough shares to sell.");
            }
            BigDecimal proceeds = ExecutionCostService.sellPrice(stock).multiply(BigDecimal.valueOf(qty));
            BigDecimal commission = ExecutionCostService.commission(proceeds);
            BigDecimal bal = trader.getBalance().add(proceeds).subtract(commission);
            trader.setBalance(bal);
            userDao.updateBalance(trader.getId(), bal);
            int remaining = h.getQuantity() - qty;
            if (remaining == 0) holdingDao.delete(trader.getId(), stock.getId());
            else holdingDao.upsert(trader.getId(), stock.getId(), remaining, h.getAvgCost());
            record(trader, TransactionType.SELL, stock.getId(), qty, proceeds, bal);
            record(trader, TransactionType.COMMISSION, stock.getId(), qty, commission.negate(), bal);
            snapshot(trader);
            gamification.awardXp(trader, 10, "Stock sale");
            badges.afterTrade(trader, holdingDao.findByUser(trader.getId()).size());
            quests.checkQuestCompletion(trader, "SELL", 0);
        } catch (SQLException e) {
            throw new FinverseException("Sell failed", e);
        }
    }

    public List<Holding> holdings(long userId) throws FinverseException {
        try { return holdingDao.findByUser(userId); }
        catch (SQLException e) { throw new FinverseException(e.getMessage(), e); }
    }

    public List<Transaction> history(long userId) throws FinverseException {
        try { return transactionDao.findByUser(userId); }
        catch (SQLException e) { throw new FinverseException(e.getMessage(), e); }
    }

    public List<Stock> allStocks() throws FinverseException {
        try { return stockDao.findAll(); }
        catch (SQLException e) { throw new FinverseException(e.getMessage(), e); }
    }

    public Stock addStock(String symbol, String name, BigDecimal price) throws FinverseException {
        try {
            if (stockDao.findBySymbol(symbol).isPresent()) {
                throw new FinverseException("Stock already exists.");
            }
            return stockDao.create(new Stock(symbol.toUpperCase(), name, price,
                    com.mycompany.finverse.model.MarketMode.SIMULATED));
        } catch (SQLException e) {
            throw new FinverseException("Could not add stock", e);
        }
    }

    public BigDecimal portfolioValue(Trader trader) throws FinverseException {
        BigDecimal total = trader.getBalance();
        for (Holding h : holdings(trader.getId())) {
            total = total.add(h.marketValue());
        }
        return total;
    }

    private void record(Trader trader, TransactionType type, Long stockId, Integer qty,
                        BigDecimal amount, BigDecimal balAfter) throws SQLException {
        Transaction tx = new Transaction();
        tx.setUserId(trader.getId());
        tx.setType(type);
        tx.setStockId(stockId);
        tx.setQuantity(qty);
        tx.setAmount(amount);
        tx.setBalanceAfter(balAfter);
        transactionDao.insert(tx);
    }

    private void snapshot(Trader trader) {
        try {
            BigDecimal value = portfolioValue(trader);
            snapshotDao.insert(trader.getId(), value);
            gamificationDao.daily(trader.getId(), value);
        } catch (Exception e) {
            log.warn("Snapshot failed: {}", e.getMessage());
        }
    }

    private void requirePositive(BigDecimal amount) throws FinverseException {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new FinverseException("Amount must be positive.");
        }
    }
}
