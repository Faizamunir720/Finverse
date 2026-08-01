package com.mycompany.finverse.model;

import java.util.List;

/**
 * Finn's Closet — complete trading/learning OUTFITS (not mixable slots).
 * <p>
 * Research (Soulbound / modular pixel cosmetics): fix one skeleton, draw each
 * look as a self-contained layer set so accessories never cross-contaminate.
 * Equipping "Bullish Finn" replaces the whole look — never stacks a chef hat
 * on diamond gloves.
 */
public final class FinnClosetCatalog {
    public enum Tier {
        BEGINNER("Beginner · Learning"),
        INTERMEDIATE("Intermediate · Markets"),
        ADVANCED("Advanced · Strategy"),
        MASTER("Master · Pro desk"),
        ELITE("Elite · Unlocks");

        private final String label;
        Tier(String label) { this.label = label; }
        public String label() { return label; }
    }

    /** One complete avatar look. */
    public record Outfit(
            String id,
            String name,
            String blurb,
            Tier tier,
            int stickerCost,
            int minLevel
    ) {}

    public static final List<Outfit> OUTFITS = List.of(
            // —— BEGINNER ——
            new Outfit("default_copper", "Default Copper Finn",
                    "Starting coin — warm smile, classic milled rim.",
                    Tier.BEGINNER, 0, 1),
            new Outfit("fresh_trader", "Fresh Trader Finn",
                    "Green reading glasses, blue headband, tiny up-chart marker.",
                    Tier.BEGINNER, 4, 1),
            new Outfit("chart_reader", "Chart Reader Finn",
                    "Paper visor + magnifier over one eye — candlestick focus.",
                    Tier.BEGINNER, 5, 2),
            new Outfit("piggy_bank", "Piggy Bank Finn",
                    "Pink pig hoodie + ears — savings & risk basics.",
                    Tier.BEGINNER, 6, 2),

            // —— INTERMEDIATE ——
            new Outfit("bullish", "Bullish Finn",
                    "Red headband, tiny bull horns — upward market energy.",
                    Tier.INTERMEDIATE, 10, 4),
            new Outfit("bearish_shield", "Bearish Shield Finn",
                    "Bear-ear hood + wooden shield — defensive in a drop.",
                    Tier.INTERMEDIATE, 10, 4),
            new Outfit("green_candle", "Green Candle Finn",
                    "Glowing green candlestick hat — celebrate green days.",
                    Tier.INTERMEDIATE, 12, 5),
            new Outfit("red_candle_shield", "Red Candle Shield Finn",
                    "Blue umbrella blocking falling red arrows — protect capital.",
                    Tier.INTERMEDIATE, 12, 5),

            // —— ADVANCED ——
            new Outfit("wall_street", "Wall Street Analyst Finn",
                    "Navy necktie + monocle — fundamentals look.",
                    Tier.ADVANCED, 18, 7),
            new Outfit("crypto_rocket", "Crypto Rocket Finn",
                    "Retro rocket pack with flame pixels — momentum.",
                    Tier.ADVANCED, 20, 7),
            new Outfit("diamond_hands", "Diamond Hands Finn",
                    "Sparkling blue diamond gloves — hold the line.",
                    Tier.ADVANCED, 20, 8),
            new Outfit("hodl_wizard", "HODL Wizard Finn",
                    "Purple star hat + crystal wand — long-term patience.",
                    Tier.ADVANCED, 22, 8),

            // —— MASTER ——
            new Outfit("gold_reserve", "Gold Reserve Finn",
                    "Polished gold shell + tiny crown — balance milestones.",
                    Tier.MASTER, 28, 10),
            new Outfit("day_trader", "Day Trader Finn",
                    "Pixel shades + smartwatch — cool under speed.",
                    Tier.MASTER, 28, 10),
            new Outfit("portfolio_manager", "Portfolio Manager Finn",
                    "Leather briefcase with green $ sticker — allocation.",
                    Tier.MASTER, 30, 11),
            new Outfit("profit_chef", "Profit Chef Finn",
                    "White toque + golden spatula — cooking profits.",
                    Tier.MASTER, 30, 11),

            // —— ELITE ——
            new Outfit("silver_sparkle", "Silver Sparkle Finn",
                    "Silver alloy body + floating white sparkles.",
                    Tier.ELITE, 38, 12),
            new Outfit("lucky_whale", "Lucky Whale Finn",
                    "Blue whale-tail hoodie — liquidity / whale status.",
                    Tier.ELITE, 40, 13),
            new Outfit("golden_trophy", "Golden Trophy Finn",
                    "Trophy pedestal + first-place ribbon.",
                    Tier.ELITE, 42, 14),
            new Outfit("market_legend", "Market Legend Finn",
                    "Red velvet cape, dollar-star brooch, sparkle halo.",
                    Tier.ELITE, 48, 15)
    );

    public static Outfit byId(String id) {
        if (id == null) {
            return null;
        }
        for (Outfit o : OUTFITS) {
            if (o.id().equals(id)) {
                return o;
            }
        }
        return null;
    }

    public static Outfit defaultOutfit() {
        return byId("default_copper");
    }

    private FinnClosetCatalog() {}
}
