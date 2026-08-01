package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.HoldingDao;
import com.mycompany.finverse.dao.OptionDao;
import com.mycompany.finverse.dao.OrderDao;
import com.mycompany.finverse.dao.StockDao;
import com.mycompany.finverse.dao.TransactionDao;
import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.exception.FinverseException;
import com.mycompany.finverse.exception.InsufficientFundsException;
import com.mycompany.finverse.model.OptionContract;
import com.mycompany.finverse.model.OptionType;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.Transaction;
import com.mycompany.finverse.model.TransactionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simplified paper options — premium and payout use the same contract multiplier
 * so options cannot become a paper-money printer.
 * <p>
 * Max loss = premium paid (already deducted at purchase).
 * Settlement credit = intrinsic × contracts × size (never invent windfall multiples).
 */
public class OptionsService {
    private static final Logger log = LoggerFactory.getLogger(OptionsService.class);
    /** Shares per contract — must appear in BOTH premium and payout. */
    private static final int CONTRACT_SIZE = 100;
    /** Educational premium ≈ 2% of (strike × contract size) per contract. */
    private static final BigDecimal PREMIUM_RATE = new BigDecimal("0.02");

    private final OptionDao optionDao = new OptionDao();
    private final StockDao stockDao = new StockDao();
    private final UserDao userDao = new UserDao();
    private final TransactionDao transactionDao = new TransactionDao();
    private final BadgeCheckService badges = new BadgeCheckService();
    private ScheduledExecutorService settler;

    public void startSettler() {
        if (settler != null) {
            return;
        }
        settler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "finverse-options-settler");
            t.setDaemon(true);
            return t;
        });
        settler.scheduleAtFixedRate(this::settleExpired, 10, 3600, TimeUnit.SECONDS);
        log.info("Options settler started");
    }

    public void stopSettler() {
        if (settler != null) {
            settler.shutdownNow();
            settler = null;
        }
    }

    /**
     * Premium scales with contract size so cost matches settlement units.
     * Max loss for the long is this premium.
     */
    public BigDecimal estimatePremium(BigDecimal strike, int contracts) {
        if (strike == null || contracts <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return strike.multiply(PREMIUM_RATE)
                .multiply(BigDecimal.valueOf(contracts))
                .multiply(BigDecimal.valueOf(CONTRACT_SIZE))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public OptionContract buyOption(Trader trader, String symbol, OptionType type,
                                    BigDecimal strike, int contracts, LocalDate expiry)
            throws FinverseException {
        if (contracts <= 0) {
            throw new FinverseException("Contracts must be positive.");
        }
        if (expiry == null || !expiry.isAfter(LocalDate.now())) {
            throw new FinverseException("Expiry must be a future date.");
        }
        try {
            Stock stock = stockDao.findBySymbol(symbol)
                    .orElseThrow(() -> new FinverseException("Stock not found."));
            BigDecimal premium = estimatePremium(strike, contracts);
            if (trader.getBalance().compareTo(premium) < 0) {
                throw new InsufficientFundsException(
                        "Insufficient balance for option premium (max you can lose).");
            }
            BigDecimal bal = trader.getBalance().subtract(premium);
            trader.setBalance(bal);
            userDao.updateBalance(trader.getId(), bal);

            OptionContract opt = new OptionContract();
            opt.setUserId(trader.getId());
            opt.setStockId(stock.getId());
            opt.setSymbol(stock.getSymbol());
            opt.setOptionType(type);
            opt.setStrikePrice(strike);
            opt.setContracts(contracts);
            opt.setPremiumPaid(premium);
            opt.setExpiryDate(expiry);
            optionDao.create(opt);

            Transaction tx = new Transaction();
            tx.setUserId(trader.getId());
            tx.setType(TransactionType.OPTION_PREMIUM);
            tx.setStockId(stock.getId());
            tx.setQuantity(contracts);
            tx.setAmount(premium);
            tx.setBalanceAfter(bal);
            transactionDao.insert(tx);

            badges.option(trader);
            log.info("Option bought: {} {} {} @ {} premium={}", type, contracts, symbol, strike, premium);
            return opt;
        } catch (Exception e) {
            if (e instanceof FinverseException fe) {
                throw fe;
            }
            throw new FinverseException("Could not buy option: " + e.getMessage(), e);
        }
    }

    public List<OptionContract> listForUser(long userId) throws FinverseException {
        try {
            return optionDao.findByUser(userId);
        } catch (Exception e) {
            throw new FinverseException(e.getMessage(), e);
        }
    }

    /**
     * Settle long options: credit intrinsic × contracts × size only.
     * Premium was already paid — out-of-the-money expires worthless (max loss = premium).
     */
    public synchronized void settleExpired() {
        try {
            List<OptionContract> due = optionDao.findUnsettledExpired(LocalDate.now());
            for (OptionContract opt : due) {
                Stock stock = stockDao.findById(opt.getStockId()).orElse(null);
                if (stock == null) {
                    continue;
                }
                BigDecimal market = stock.getCurrentPrice();
                BigDecimal strike = opt.getStrikePrice();
                BigDecimal perShareIntrinsic;
                if (opt.getOptionType() == OptionType.CALL) {
                    perShareIntrinsic = market.subtract(strike).max(BigDecimal.ZERO);
                } else {
                    perShareIntrinsic = strike.subtract(market).max(BigDecimal.ZERO);
                }
                // Realistic differential only — same multiplier as premium
                BigDecimal payout = perShareIntrinsic
                        .multiply(BigDecimal.valueOf(opt.getContracts()))
                        .multiply(BigDecimal.valueOf(CONTRACT_SIZE))
                        .setScale(2, RoundingMode.HALF_UP);

                // Sanity: never invent more than the strike-price differential allows
                BigDecimal maxRealistic = strike
                        .multiply(BigDecimal.valueOf(opt.getContracts()))
                        .multiply(BigDecimal.valueOf(CONTRACT_SIZE));
                if (payout.compareTo(maxRealistic) > 0) {
                    payout = maxRealistic;
                }

                optionDao.markSettled(opt.getId(), payout);

                if (payout.compareTo(BigDecimal.ZERO) > 0) {
                    var person = userDao.findById(opt.getUserId()).orElse(null);
                    if (person instanceof Trader trader) {
                        BigDecimal bal = trader.getBalance().add(payout);
                        trader.setBalance(bal);
                        userDao.updateBalance(trader.getId(), bal);
                        Transaction tx = new Transaction();
                        tx.setUserId(trader.getId());
                        tx.setType(TransactionType.OPTION_PAYOUT);
                        tx.setStockId(opt.getStockId());
                        tx.setQuantity(opt.getContracts());
                        tx.setAmount(payout);
                        tx.setBalanceAfter(bal);
                        transactionDao.insert(tx);
                    }
                }
                log.info("Settled option #{} intrinsic/share={} payout={} (premium was {})",
                        opt.getId(), perShareIntrinsic, payout, opt.getPremiumPaid());
            }
        } catch (Exception e) {
            log.warn("Option settle failed: {}", e.getMessage());
        }
    }
}
