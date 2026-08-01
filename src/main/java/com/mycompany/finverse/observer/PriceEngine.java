package com.mycompany.finverse.observer;

import com.mycompany.finverse.dao.HoldingDao;
import com.mycompany.finverse.dao.StockDao;
import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.MarketMode;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.BadgeCheckService;
import com.mycompany.finverse.service.MarketDataService;
import com.mycompany.finverse.service.MarketHoursService;
import com.mycompany.finverse.service.OrderEngineService;
import com.mycompany.finverse.util.ConfigLoader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Subject in the Observer pattern — pushes price updates to registered UIs.
 * Simulated moves are percentage-based; ticks freeze when the market is closed.
 */
public class PriceEngine {
    private static final Logger log = LoggerFactory.getLogger(PriceEngine.class);
    private static PriceEngine instance;

    /** Per-tick return roughly in [-2%, +2%], mild upward drift bias off. */
    private static final double MAX_ABS_PCT = 0.02;
    /** Long Game: hold a position at least this long (wall clock). */
    private static final Duration LONG_GAME_HOLD = Duration.ofHours(24);

    private final List<PriceObserver> observers = new CopyOnWriteArrayList<>();
    private final StockDao stockDao = new StockDao();
    private final MarketDataService marketDataService = new MarketDataService();
    private final Random random = new Random();
    private ScheduledExecutorService scheduler;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile MarketMode globalMode = MarketMode.valueOf(ConfigLoader.defaultMarketMode());

    private PriceEngine() {}

    public static synchronized PriceEngine getInstance() {
        if (instance == null) {
            instance = new PriceEngine();
        }
        return instance;
    }

    public void addObserver(PriceObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(PriceObserver observer) {
        observers.remove(observer);
    }

    public MarketMode getGlobalMode() {
        return globalMode;
    }

    public void setGlobalMode(MarketMode mode) {
        this.globalMode = mode;
        try {
            stockDao.setGlobalMode(mode);
        } catch (Exception e) {
            log.warn("Could not persist global mode", e);
        }
    }

    public void start() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "finverse-price-engine");
            t.setDaemon(true);
            return t;
        });
        int seconds = ConfigLoader.marketPollSeconds();
        scheduler.scheduleAtFixedRate(this::tick, 1, seconds, TimeUnit.SECONDS);
        log.info("PriceEngine started ({}s interval, mode={})", seconds, globalMode);
    }

    public void stop() {
        running.set(false);
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    private void tick() {
        try {
            // Same source of truth as Trade Gym — freeze when closed
            if (!MarketHoursService.getInstance().isOpen()) {
                return;
            }
            List<Stock> stocks = stockDao.findAll();
            for (Stock stock : stocks) {
                MarketMode effective = globalMode == MarketMode.LIVE
                        ? MarketMode.LIVE
                        : (stock.getMode() != null ? stock.getMode() : MarketMode.SIMULATED);

                BigDecimal newPrice;
                if (effective == MarketMode.LIVE) {
                    newPrice = marketDataService.fetchLivePrice(stock.getSymbol())
                            .orElseGet(() -> simulateStep(stock.getCurrentPrice()));
                } else {
                    newPrice = simulateStep(stock.getCurrentPrice());
                }
                if (stock.getPendingNewsImpact() != null && stock.getPendingNewsImpact().signum() != 0) {
                    newPrice = newPrice.multiply(BigDecimal.ONE.add(stock.getPendingNewsImpact()))
                            .setScale(2, RoundingMode.HALF_UP);
                    stock.setPendingNewsImpact(BigDecimal.ZERO);
                }
                stock.setCurrentPrice(newPrice);
                stock.setDayHigh(stock.getDayHigh() == null || newPrice.compareTo(stock.getDayHigh()) > 0
                        ? newPrice : stock.getDayHigh());
                stock.setDayLow(stock.getDayLow() == null || newPrice.compareTo(stock.getDayLow()) < 0
                        ? newPrice : stock.getDayLow());
                stockDao.updateMarketFields(stock);
                checkSteadyHandsFromCost(stock, newPrice);
                notifyObservers(stock);
            }
            checkLongGameHolds();
            new OrderEngineService().checkPendingOrders();
        } catch (Exception e) {
            log.warn("PriceEngine tick failed: {}", e.getMessage());
        }
    }

    /**
     * Steady Hands: still holding after price fell ≥10% below your average cost.
     * Matches badge copy — not a random dayHigh quirk.
     */
    private void checkSteadyHandsFromCost(Stock stock, BigDecimal newPrice) {
        try {
            HoldingDao holdings = new HoldingDao();
            BadgeCheckService badges = new BadgeCheckService();
            BigDecimal threshold = new BigDecimal("0.90");
            for (Trader trader : new UserDao().findAllTraders()) {
                for (Holding holding : holdings.findByUser(trader.getId())) {
                    if (holding.getStockId() != stock.getId() || holding.isSurvivedTenPctDrop()) {
                        continue;
                    }
                    if (holding.getAvgCost() == null || holding.getAvgCost().signum() <= 0) {
                        continue;
                    }
                    BigDecimal dropLine = holding.getAvgCost().multiply(threshold);
                    if (newPrice.compareTo(dropLine) <= 0) {
                        holdings.markSurvivedTenPct(trader.getId(), stock.getId());
                        badges.steadyHands(trader);
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Steady-hands tracking failed", e);
        }
    }

    /** Long Game: held any position for ≥24h wall clock. */
    private void checkLongGameHolds() {
        try {
            HoldingDao holdings = new HoldingDao();
            BadgeCheckService badges = new BadgeCheckService();
            LocalDateTime now = LocalDateTime.now();
            for (Trader trader : new UserDao().findAllTraders()) {
                for (Holding holding : holdings.findByUser(trader.getId())) {
                    if (holding.getOpenedAt() == null) {
                        continue;
                    }
                    if (Duration.between(holding.getOpenedAt(), now).compareTo(LONG_GAME_HOLD) >= 0) {
                        badges.longGame(trader);
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.debug("Long-game tracking failed", e);
        }
    }

    /** Geometric / percentage step — same relative wiggle at $10 or $500. */
    private BigDecimal simulateStep(BigDecimal current) {
        double base = current == null || current.signum() <= 0 ? 100.0 : current.doubleValue();
        double pct = (random.nextDouble() * 2.0 - 1.0) * MAX_ABS_PCT; // [-2%, +2%]
        double next = Math.max(0.50, base * (1.0 + pct));
        return BigDecimal.valueOf(next).setScale(2, RoundingMode.HALF_UP);
    }

    private void notifyObservers(Stock stock) {
        for (PriceObserver o : observers) {
            try {
                o.onPriceUpdate(stock);
            } catch (Exception e) {
                log.warn("Observer error: {}", e.getMessage());
            }
        }
    }
}
