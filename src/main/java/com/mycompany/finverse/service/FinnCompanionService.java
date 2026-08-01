package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.StockDao;
import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Finn — persistent coin companion (chrome / Market Wire), not a lesson host.
 * <p>
 * Mood is recalculated continuously from live signals (diversification, market hours,
 * days since check-in, streak, level) — not only after quizzes.
 */
public class FinnCompanionService {
    public enum Stage { COPPER, SILVER, GOLD, PLATINUM, DIAMOND }
    public enum Mood { CALM, HAPPY, WORRIED, SLEEPY, PROUD, RESTING }

    private static final double WORRY_CONCENTRATION = 50.0;
    private static final double HAPPY_CONCENTRATION = 48.0;
    private static final double SLEEPY_CASH_PCT = 90.0;

    private static volatile Mood temporaryMood;
    private static volatile long temporaryUntilMs;

    private static Boolean wasMarketOpen;
    private static int lastSeenStopLossFills = -1;
    private static long lastProactiveMs;
    private static String lastProactiveKey = "";

    private static final String[] CLICK_FACTS = {
            "Finn fact: diversification = don't put every coin in one jar.",
            "Finn fact: a stop-loss is a plan you set before you panic.",
            "Finn fact: cash in the vault isn't lazy — it's waiting for a good window.",
            "Finn fact: price wiggles are weather. Your plan is the raincoat.",
            "Finn fact: ownership means a slice of the company — not a lottery ticket.",
            "Finn fact: still counting… every quiet day in the vault taught patience.",
            "Finn fact: markets close. Coins rest. That is allowed.",
            "Finn fact: one brave tiny trade beats one huge guess."
    };

    public static Stage stageForLevel(int level) {
        if (level >= 9) return Stage.DIAMOND;
        if (level >= 7) return Stage.PLATINUM;
        if (level >= 5) return Stage.GOLD;
        if (level >= 3) return Stage.SILVER;
        return Stage.COPPER;
    }

    public static String stageLabel(Stage s) {
        return switch (s) {
            case COPPER -> "Copper Finn";
            case SILVER -> "Silver Finn";
            case GOLD -> "Gold Finn";
            case PLATINUM -> "Platinum Finn";
            case DIAMOND -> "Diamond Finn";
        };
    }

    /** Legacy PNG name — prefer PixelFinn painting in chrome. */
    public static String iconName(Stage stage, Mood mood) {
        String base = "finn_" + stage.name().toLowerCase();
        return switch (mood) {
            case WORRIED -> base + "_worried.png";
            case SLEEPY, RESTING -> base + "_sleepy.png";
            case PROUD -> base + "_proud.png";
            case HAPPY -> base + "_happy.png";
            default -> base + ".png";
        };
    }

    public static void flashProud() {
        temporaryMood = Mood.PROUD;
        temporaryUntilMs = System.currentTimeMillis() + 90_000;
    }

    public static long daysSinceCheckin(Trader trader) {
        if (trader == null || trader.getLastCheckinDate() == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(trader.getLastCheckinDate(), LocalDate.now());
    }

    /**
     * Continuous mood from portfolio + habit + market + level signals together.
     */
    public static Mood moodFor(Trader trader, RiskAnalyticsService risk, TradingService trading,
                               MarketHoursService hours) {
        if (temporaryMood != null && System.currentTimeMillis() < temporaryUntilMs) {
            return temporaryMood;
        }
        temporaryMood = null;

        long daysAway = daysSinceCheckin(trader);
        int streak = trader != null ? trader.getCheckinStreak() : 0;
        int level = trader != null ? trader.getLevel() : 1;
        boolean marketOpen = hours == null || hours.isOpen();

        if (!marketOpen) {
            if (daysAway >= 3) {
                return Mood.SLEEPY;
            }
            return Mood.RESTING;
        }

        // Missed check-ins — Finn gets anxious (has seen coins go quiet)
        if (daysAway >= 3) {
            return Mood.WORRIED;
        }

        try {
            List<Holding> holdings = trading.holdings(trader.getId());
            BigDecimal portfolio = trading.portfolioValue(trader);
            if (portfolio.compareTo(BigDecimal.ZERO) <= 0) {
                return streak >= 2 ? Mood.CALM : Mood.CALM;
            }

            double cashPct = trader.getBalance()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(portfolio, 2, RoundingMode.HALF_UP)
                    .doubleValue();
            double conc = risk.getConcentrationRisk(trader);
            int distinct = holdings.size();

            if (distinct >= 1 && conc >= WORRY_CONCENTRATION) {
                return Mood.WORRIED;
            }
            if (cashPct >= SLEEPY_CASH_PCT && distinct == 0) {
                return Mood.SLEEPY;
            }
            // Streak + diversified + level → proud / happy
            if (streak >= 3 && distinct >= 2 && conc < HAPPY_CONCENTRATION) {
                return Mood.PROUD;
            }
            if (level >= 5 && distinct >= 2 && conc < HAPPY_CONCENTRATION) {
                return Mood.HAPPY;
            }
            if (distinct >= 2 && conc < HAPPY_CONCENTRATION) {
                return Mood.HAPPY;
            }
            if (distinct >= 1 && conc < 55) {
                return Mood.HAPPY;
            }
            if (streak >= 1) {
                return Mood.CALM;
            }
            return Mood.CALM;
        } catch (Exception e) {
            return Mood.CALM;
        }
    }

    public static String moodCaption(Mood mood) {
        return switch (mood) {
            case HAPPY -> "Finn feels balanced";
            case WORRIED -> "Finn looks worried — too much in one jar?";
            case SLEEPY -> "Finn is sleepy… put some coins to work";
            case PROUD -> "Finn is proud of you!";
            case RESTING -> "still counting… (market closed)";
            default -> "Finn is watching with you";
        };
    }

    /** Random Market Wire–style finance fact for click delight (no gameplay effect). */
    public static String randomClickFact() {
        return CLICK_FACTS[ThreadLocalRandom.current().nextInt(CLICK_FACTS.length)];
    }

    /**
     * Finn-initiated wire lines not tied to quiz results — market open, quiet vault, stop-loss fill.
     * Returns null when nothing proactive should interrupt the normal ticker.
     */
    public static String maybeProactiveWire(Trader trader, boolean marketOpen) {
        long now = System.currentTimeMillis();
        if (now - lastProactiveMs < 50_000) {
            syncMarketState(marketOpen, trader);
            return null;
        }

        if (wasMarketOpen != null && !wasMarketOpen && marketOpen) {
            wasMarketOpen = true;
            com.mycompany.finverse.audio.SoundManager.get()
                    .play(com.mycompany.finverse.audio.SoundManager.MARKET_OPEN);
            return markProactive("open", "Finn says: markets just opened — still counting with you.");
        }
        if (wasMarketOpen != null && wasMarketOpen && !marketOpen) {
            wasMarketOpen = false;
            com.mycompany.finverse.audio.SoundManager.get()
                    .play(com.mycompany.finverse.audio.SoundManager.MARKET_CLOSE);
            return markProactive("close", "Finn says: tape's asleep — still counting in the quiet.");
        }
        syncMarketState(marketOpen, trader);

        if (trader != null) {
            long daysAway = daysSinceCheckin(trader);
            if (daysAway >= 3 && !"miss".equals(lastProactiveKey)) {
                return markProactive("miss",
                        "Finn says: vault's been quiet " + daysAway + " days — I miss your check-ins.");
            }
            if (lastSeenStopLossFills >= 0 && trader.getStopLossFills() > lastSeenStopLossFills) {
                lastSeenStopLossFills = trader.getStopLossFills();
                return markProactive("sl", "Finn says: your stop-loss filled — safety net did its job.");
            }
            lastSeenStopLossFills = trader.getStopLossFills();
        }
        return null;
    }

    private static void syncMarketState(boolean marketOpen, Trader trader) {
        if (wasMarketOpen == null) {
            wasMarketOpen = marketOpen;
        }
        if (trader != null && lastSeenStopLossFills < 0) {
            lastSeenStopLossFills = trader.getStopLossFills();
        }
    }

    private static String markProactive(String key, String line) {
        lastProactiveKey = key;
        lastProactiveMs = System.currentTimeMillis();
        return line;
    }

    public static String wireLine(Trader trader, boolean marketOpen, String headlineOrNull,
                                  Mood mood, String hotSymbol) {
        String proactive = maybeProactiveWire(trader, marketOpen);
        if (proactive != null) {
            return proactive;
        }
        if (!marketOpen) {
            return "Finn says: still counting… markets are closed.";
        }
        if (headlineOrNull != null && !headlineOrNull.isBlank()) {
            return "Finn says: " + trim(headlineOrNull, 72);
        }
        return switch (mood) {
            case WORRIED -> "Finn says: maybe peek at diversification?";
            case SLEEPY -> "Finn says: idle cash is napping… a small trade could wake it";
            case PROUD -> "Finn says: nice discipline — keep that safety net ready";
            case HAPPY -> hotSymbol != null
                    ? "Finn says: markets are open, keep an eye on " + hotSymbol
                    : "Finn says: looking balanced today — nice work";
            case RESTING -> "Finn says: still counting… (market closed)";
            default -> hotSymbol != null
                    ? "Finn says: markets are open, keep an eye on " + hotSymbol
                    : "Finn says: markets are open — take it one trade at a time";
        };
    }

    private static String trim(String s, int max) {
        s = s.replace('\n', ' ').trim();
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    public static boolean isBullishMood() {
        try {
            List<Stock> stocks = new StockDao().findAll();
            if (stocks.isEmpty()) {
                return true;
            }
            int up = 0;
            int down = 0;
            for (Stock s : stocks) {
                BigDecimal hi = s.getDayHigh();
                BigDecimal lo = s.getDayLow();
                BigDecimal px = s.getCurrentPrice();
                if (hi == null || lo == null || px == null) {
                    continue;
                }
                if (hi.compareTo(lo) == 0) {
                    continue;
                }
                BigDecimal mid = hi.add(lo).divide(BigDecimal.valueOf(2), 4, RoundingMode.HALF_UP);
                if (px.compareTo(mid) >= 0) {
                    up++;
                } else {
                    down++;
                }
            }
            if (up == 0 && down == 0) {
                return true;
            }
            return up >= down;
        } catch (Exception e) {
            return true;
        }
    }
}
