package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.HoldingDao;
import com.mycompany.finverse.dao.OrderDao;
import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.util.DbConnectionManager;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 14-day seasons. Never wipe silently.
 * <p>
 * When a season ends: schedule a 48h grace countdown, surface a banner + summary,
 * then reset only cash/holdings/orders. XP, level, stickers, badges stay.
 */
public class SeasonService {
    private static final Logger log = LoggerFactory.getLogger(SeasonService.class);
    private static final Preferences PREFS = Preferences.userRoot().node("finverse/seasons");
    private static final Duration GRACE = Duration.ofHours(48);

    private final UserDao users = new UserDao();
    private final HoldingDao holdings = new HoldingDao();
    private final OrderDao orders = new OrderDao();
    private ScheduledExecutorService scheduler;

    /** Snapshot captured when grace begins — for the summary screen. */
    public record SeasonSummary(
            long seasonId,
            BigDecimal finalBalance,
            int holdingCount,
            String bestSymbol,
            int badgeHintCount,
            Instant wipeAt
    ) {}

    public void start() {
        ensureSeason();
        if (scheduler != null) {
            return;
        }
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "finverse-seasons");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::tick, 1, 30, TimeUnit.MINUTES);
        tick();
    }

    public void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    private void ensureSeason() {
        try (Statement s = DbConnectionManager.getConnection().createStatement()) {
            s.execute("""
                    INSERT INTO seasons(started_at, ends_at, active)
                    SELECT CURRENT_TIMESTAMP, DATEADD('DAY', 14, CURRENT_TIMESTAMP), TRUE
                    WHERE NOT EXISTS (SELECT 1 FROM seasons WHERE active = TRUE)
                    """);
        } catch (Exception e) {
            log.debug("ensureSeason: {}", e.getMessage());
        }
    }

    /** Called on a timer — schedule grace only. Wipe runs after UI summary. */
    public synchronized void tick() {
        try {
            ensureSeason();
            maybeBeginGracePeriod();
            // Never silent-wipe here — MainFrame shows summary, then executeVaultReset()
        } catch (Exception e) {
            log.warn("Season tick failed: {}", e.getMessage());
        }
    }

    /** Legacy name used by older hooks — now safe (grace, not silent wipe). */
    public void rollIfDue() {
        tick();
    }

    private void maybeBeginGracePeriod() throws Exception {
        if (PREFS.getLong("pendingWipeAtMs", 0L) > 0) {
            return; // already in grace
        }
        Connection c = DbConnectionManager.getConnection();
        try (Statement s = c.createStatement();
             ResultSet r = s.executeQuery(
                     "SELECT id FROM seasons WHERE active=TRUE AND ends_at<=CURRENT_TIMESTAMP")) {
            if (!r.next()) {
                return;
            }
            long seasonId = r.getLong(1);
            // Snapshot leaderboard scores before grace
            try {
                for (LeaderboardService.Entry e : new LeaderboardService().rankings()) {
                    try (PreparedStatement p = c.prepareStatement(
                            "MERGE INTO season_leaderboard(season_id,user_id,score,discipline) "
                                    + "KEY(season_id,user_id) VALUES(?,?,?,?)")) {
                        p.setLong(1, seasonId);
                        p.setLong(2, e.userId());
                        p.setBigDecimal(3, e.score());
                        p.setInt(4, e.discipline());
                        p.executeUpdate();
                    }
                }
            } catch (Exception ignored) {
            }
            Instant wipeAt = Instant.now().plus(GRACE);
            PREFS.putLong("pendingWipeAtMs", wipeAt.toEpochMilli());
            PREFS.putLong("endingSeasonId", seasonId);
            PREFS.putBoolean("summaryShown", false);
            captureSummariesForAllTraders();
            log.info("Season {} entered 48h grace — wipe at {}", seasonId, wipeAt);
        }
    }

    private void captureSummariesForAllTraders() {
        try {
            for (Trader t : users.findAllTraders()) {
                String key = "summary." + t.getId();
                List<Holding> hs = holdings.findByUser(t.getId());
                String best = hs.isEmpty() ? "—" : hs.stream()
                        .max((a, b) -> a.marketValue().compareTo(b.marketValue()))
                        .map(Holding::getSymbol).orElse("—");
                PREFS.put(key + ".balance", t.getBalance().toPlainString());
                PREFS.putInt(key + ".holdings", hs.size());
                PREFS.put(key + ".best", best);
            }
            PREFS.flush();
        } catch (Exception e) {
            log.debug("summary capture: {}", e.getMessage());
        }
    }

    public boolean isInGracePeriod() {
        long at = PREFS.getLong("pendingWipeAtMs", 0L);
        return at > 0 && Instant.now().toEpochMilli() < at;
    }

    public boolean isWipeDue() {
        long at = PREFS.getLong("pendingWipeAtMs", 0L);
        return at > 0 && Instant.now().toEpochMilli() >= at;
    }

    /** Banner text for MainFrame, or null if nothing to show. */
    public String bannerMessage() {
        long at = PREFS.getLong("pendingWipeAtMs", 0L);
        if (at <= 0) {
            // Also warn in last 48h before official ends_at
            try {
                Connection c = DbConnectionManager.getConnection();
                try (Statement s = c.createStatement();
                     ResultSet r = s.executeQuery(
                             "SELECT ends_at FROM seasons WHERE active=TRUE")) {
                    if (r.next()) {
                        LocalDateTime ends = r.getTimestamp(1).toLocalDateTime();
                        Duration left = Duration.between(LocalDateTime.now(), ends);
                        if (!left.isNegative() && left.compareTo(GRACE) <= 0) {
                            long hours = Math.max(1, left.toHours());
                            return "Season ends in ~" + hours
                                    + "h — then a 48h notice before vault reset (XP & badges stay).";
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            return null;
        }
        if (isWipeDue()) {
            return "Season vault reset is ready — opening summary…";
        }
        Duration left = Duration.ofMillis(at - Instant.now().toEpochMilli());
        long hours = Math.max(0, left.toHours());
        long mins = Math.max(0, left.toMinutes() % 60);
        return "New season soon — vault cash/holdings reset in "
                + hours + "h " + mins + "m. XP, level, stickers & badges are safe.";
    }

    public SeasonSummary summaryFor(Trader t) {
        if (t == null) {
            return null;
        }
        long wipeAt = PREFS.getLong("pendingWipeAtMs", 0L);
        String key = "summary." + t.getId();
        BigDecimal bal;
        try {
            bal = new BigDecimal(PREFS.get(key + ".balance", t.getBalance().toPlainString()));
        } catch (Exception e) {
            bal = t.getBalance();
        }
        return new SeasonSummary(
                PREFS.getLong("endingSeasonId", 0L),
                bal,
                PREFS.getInt(key + ".holdings", 0),
                PREFS.get(key + ".best", "—"),
                0,
                wipeAt > 0 ? Instant.ofEpochMilli(wipeAt) : Instant.now().plus(GRACE)
        );
    }

    public boolean needsSummaryPrompt() {
        return PREFS.getLong("pendingWipeAtMs", 0L) > 0 && !PREFS.getBoolean("summaryShown", false);
    }

    public void markSummaryShown() {
        PREFS.putBoolean("summaryShown", true);
    }

    /**
     * Reset cash + holdings + orders only. Never touches XP, level, badges, stickers.
     */
    public synchronized void executeVaultReset(String reason) {
        try {
            long seasonId = PREFS.getLong("endingSeasonId", 0L);
            for (Trader t : users.findAllTraders()) {
                t.setBalance(new BigDecimal("10000"));
                users.updateBalance(t.getId(), t.getBalance());
                for (Holding h : holdings.findByUser(t.getId())) {
                    holdings.delete(t.getId(), h.getStockId());
                }
                orders.deleteAllForUser(t.getId());
            }
            if (seasonId > 0) {
                try (Statement s = DbConnectionManager.getConnection().createStatement()) {
                    s.execute("UPDATE seasons SET active=FALSE WHERE id=" + seasonId);
                }
            }
            PREFS.remove("pendingWipeAtMs");
            PREFS.remove("endingSeasonId");
            PREFS.putBoolean("summaryShown", false);
            ensureSeason();
            log.info("Season vault reset complete ({}) — progress currencies preserved", reason);
        } catch (Exception e) {
            log.warn("Season wipe failed: {}", e.getMessage());
        }
    }

    /** Hours until wipe during grace, or -1 if not in grace. */
    public long hoursUntilWipe() {
        long at = PREFS.getLong("pendingWipeAtMs", 0L);
        if (at <= 0) {
            return -1;
        }
        return Math.max(0, Duration.ofMillis(at - Instant.now().toEpochMilli()).toHours());
    }

    public String wipeAtLocalLabel() {
        long at = PREFS.getLong("pendingWipeAtMs", 0L);
        if (at <= 0) {
            return "";
        }
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(at), ZoneId.systemDefault()).toString();
    }
}
