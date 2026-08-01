package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.FinnClosetCatalog.Outfit;
import java.awt.Color;
import java.awt.Graphics2D;

/**
 * High-definition exclusive outfit layers for Finn (Y2K / chibi pixel craft).
 * <p>
 * Research applied: silhouette-first props, 1px dark outline, 2–3 shade ramps
 * per part, negative space between prop and coin, held items that break
 * symmetry. Each outfit is a sealed set — never shares pieces with another look.
 */
final class FinnOutfitArt {
    static final Color OUT = Color.decode("#3B2A1E");
    static final Color GOLD = Color.decode("#D9A441");
    static final Color GOLD_DK = Color.decode("#8C6A1E");
    static final Color FACE = Color.decode("#F0C878");
    static final Color FACE_HI = Color.decode("#F8DFA0");
    static final Color FACE_LO = Color.decode("#C9924A");
    static final Color BLUSH = Color.decode("#F4978E");
    static final Color LIMB = Color.decode("#8C6A1E");
    static final Color SILVER = Color.decode("#C5CDD8");
    static final Color SILVER_HI = Color.decode("#E8EEF5");
    static final Color SILVER_DK = Color.decode("#7A8494");

    private static final Color WIRE = Color.decode("#1A120C");
    private static final Color GREEN = Color.decode("#16A34A");
    private static final Color GREEN_LT = Color.decode("#4ADE80");
    private static final Color GREEN_DK = Color.decode("#15803D");
    private static final Color RED = Color.decode("#DC2626");
    private static final Color RED_DK = Color.decode("#991B1B");
    private static final Color BLUE = Color.decode("#2563EB");
    private static final Color BLUE_LT = Color.decode("#93C5FD");
    private static final Color PINK = Color.decode("#F472B6");
    private static final Color PINK_LT = Color.decode("#FBCFE8");
    private static final Color PINK_DK = Color.decode("#DB2777");
    private static final Color BROWN = Color.decode("#8B5A2B");
    private static final Color BROWN_LT = Color.decode("#C4A574");
    private static final Color BROWN_DK = Color.decode("#5C3A21");
    private static final Color NAVY = Color.decode("#1E3A5F");
    private static final Color PURPLE = Color.decode("#6B21A8");
    private static final Color PURPLE_LT = Color.decode("#A855F7");
    private static final Color GOLD_METAL = Color.decode("#E8B923");
    private static final Color GOLD_METAL_DK = Color.decode("#A67C00");

    private FinnOutfitArt() {}

    static void paintBack(Graphics2D g, int ox, int oy, int s, Outfit outfit, int phase) {
        if (outfit == null) {
            return;
        }
        switch (outfit.id()) {
            case "crypto_rocket" -> paintRocketBack(g, ox, oy, s, phase);
            case "market_legend" -> paintLegendCapeBack(g, ox, oy, s);
            case "golden_trophy" -> paintTrophyCup(g, ox, oy, s);
            case "bearish_shield" -> paintWoodenShield(g, ox, oy, s, true);
            case "hodl_wizard" -> paintWizardCapeBack(g, ox, oy, s);
            case "bullish" -> paintBullArrowBack(g, ox, oy, s);
            default -> {
            }
        }
    }

    /**
     * Costume / dress layer over the lower coin (after body+face, before handheld props).
     * Gives each look a readable “outfit” silhouette, not just a floating hat.
     */
    static void paintDress(Graphics2D g, int ox, int oy, int s, Outfit outfit) {
        if (outfit == null) {
            return;
        }
        switch (outfit.id()) {
            case "fresh_trader" -> {
                // tiny blue study vest
                fill(g, ox, oy, s, 10, 28, 20, 8, BLUE);
                fill(g, ox, oy, s, 11, 29, 18, 6, Color.decode("#3B82F6"));
                fill(g, ox, oy, s, 18, 28, 4, 8, Color.decode("#1E40AF")); // zipper
                fill(g, ox, oy, s, 12, 30, 2, 2, Color.WHITE);
                fill(g, ox, oy, s, 26, 30, 2, 2, Color.WHITE);
                outlineBox(g, ox, oy, s, 10, 28, 20, 8);
            }
            case "piggy_bank" -> {
                // pink hoodie body wrap (dress silhouette)
                fill(g, ox, oy, s, 7, 26, 26, 12, PINK);
                fill(g, ox, oy, s, 8, 27, 24, 10, PINK_LT);
                fill(g, ox, oy, s, 9, 34, 22, 3, PINK_DK); // hem
                // pocket
                fill(g, ox, oy, s, 14, 30, 12, 5, PINK_DK);
                fill(g, ox, oy, s, 15, 31, 10, 3, PINK);
                outlineBox(g, ox, oy, s, 7, 26, 26, 12);
            }
            case "bullish" -> {
                // red athletic sash / jersey bottom
                fill(g, ox, oy, s, 9, 29, 22, 7, RED);
                fill(g, ox, oy, s, 10, 30, 20, 5, Color.decode("#F87171"));
                fill(g, ox, oy, s, 18, 29, 4, 7, Color.WHITE); // stripe
                outlineBox(g, ox, oy, s, 9, 29, 22, 7);
            }
            case "bearish_shield" -> {
                // fuzzy brown hoodie torso
                fill(g, ox, oy, s, 8, 28, 24, 10, BROWN);
                fill(g, ox, oy, s, 9, 29, 22, 8, Color.decode("#A67C52"));
                fill(g, ox, oy, s, 16, 32, 8, 4, BROWN_DK);
                outlineBox(g, ox, oy, s, 8, 28, 24, 10);
            }
            case "wall_street" -> {
                // navy blazer + white shirt collar
                fill(g, ox, oy, s, 9, 27, 22, 11, NAVY);
                fill(g, ox, oy, s, 10, 28, 20, 9, Color.decode("#25456F"));
                fill(g, ox, oy, s, 16, 27, 8, 4, Color.WHITE); // collar
                fill(g, ox, oy, s, 17, 28, 6, 2, Color.decode("#E5E7EB"));
                // lapels
                fill(g, ox, oy, s, 11, 28, 4, 8, Color.decode("#0F2744"));
                fill(g, ox, oy, s, 25, 28, 4, 8, Color.decode("#0F2744"));
                outlineBox(g, ox, oy, s, 9, 27, 22, 11);
            }
            case "diamond_hands" -> {
                // sparkly blue romper hem
                fill(g, ox, oy, s, 10, 30, 20, 6, Color.decode("#0EA5E9"));
                fill(g, ox, oy, s, 11, 31, 18, 4, Color.decode("#38BDF8"));
                fill(g, ox, oy, s, 14, 32, 2, 2, Color.WHITE);
                fill(g, ox, oy, s, 24, 32, 2, 2, Color.WHITE);
                outlineBox(g, ox, oy, s, 10, 30, 20, 6);
            }
            case "hodl_wizard" -> {
                // purple robe hem + gold trim
                fill(g, ox, oy, s, 8, 28, 24, 12, PURPLE);
                fill(g, ox, oy, s, 9, 29, 22, 10, Color.decode("#7E22CE"));
                fill(g, ox, oy, s, 8, 37, 24, 2, GOLD_METAL);
                fill(g, ox, oy, s, 18, 30, 4, 8, PURPLE_LT); // front panel
                outlineBox(g, ox, oy, s, 8, 28, 24, 12);
            }
            case "day_trader" -> {
                // black tee
                fill(g, ox, oy, s, 10, 28, 20, 8, Color.decode("#111827"));
                fill(g, ox, oy, s, 11, 29, 18, 6, Color.decode("#1F2937"));
                fill(g, ox, oy, s, 17, 30, 6, 3, GREEN); // tiny ticker stripe
                outlineBox(g, ox, oy, s, 10, 28, 20, 8);
            }
            case "portfolio_manager" -> {
                // charcoal suit jacket
                fill(g, ox, oy, s, 9, 27, 22, 11, Color.decode("#374151"));
                fill(g, ox, oy, s, 10, 28, 20, 9, Color.decode("#4B5563"));
                fill(g, ox, oy, s, 17, 27, 6, 3, Color.WHITE);
                fill(g, ox, oy, s, 12, 32, 3, 3, GOLD_METAL); // cufflink hint
                outlineBox(g, ox, oy, s, 9, 27, 22, 11);
            }
            case "profit_chef" -> {
                // white apron dress
                fill(g, ox, oy, s, 11, 26, 18, 14, Color.WHITE);
                fill(g, ox, oy, s, 12, 27, 16, 12, Color.decode("#F3F4F6"));
                fill(g, ox, oy, s, 11, 26, 18, 2, Color.decode("#E5E7EB"));
                // pocket + $ stitch
                fill(g, ox, oy, s, 16, 32, 8, 5, Color.decode("#E5E7EB"));
                fill(g, ox, oy, s, 19, 33, 2, 3, GREEN);
                outlineBox(g, ox, oy, s, 11, 26, 18, 14);
            }
            case "lucky_whale" -> {
                // blue whale hoodie dress + belly
                fill(g, ox, oy, s, 7, 24, 26, 14, Color.decode("#0EA5E9"));
                fill(g, ox, oy, s, 8, 25, 24, 12, Color.decode("#38BDF8"));
                fill(g, ox, oy, s, 12, 30, 16, 7, Color.decode("#E0F2FE")); // belly
                // flipper sides
                fill(g, ox, oy, s, 4, 30, 5, 4, Color.decode("#0284C7"));
                fill(g, ox, oy, s, 31, 30, 5, 4, Color.decode("#0284C7"));
                outlineBox(g, ox, oy, s, 7, 24, 26, 14);
            }
            case "market_legend" -> {
                // gold-trim royal tunic under cape
                fill(g, ox, oy, s, 10, 28, 20, 10, RED_DK);
                fill(g, ox, oy, s, 11, 29, 18, 8, RED);
                fill(g, ox, oy, s, 10, 36, 20, 2, GOLD_METAL);
                fill(g, ox, oy, s, 18, 30, 4, 6, GOLD_METAL);
                outlineBox(g, ox, oy, s, 10, 28, 20, 10);
            }
            case "gold_reserve" -> {
                // ornate gold sash dress
                fill(g, ox, oy, s, 10, 29, 20, 8, GOLD_METAL_DK);
                fill(g, ox, oy, s, 11, 30, 18, 6, GOLD_METAL);
                fill(g, ox, oy, s, 18, 31, 4, 4, Color.WHITE);
                outlineBox(g, ox, oy, s, 10, 29, 20, 8);
            }
            case "chart_reader" -> {
                // analyst vest with chart pocket
                fill(g, ox, oy, s, 10, 28, 20, 8, Color.decode("#78716C"));
                fill(g, ox, oy, s, 11, 29, 18, 6, Color.decode("#A8A29E"));
                // mini green/red candle print on pocket
                fill(g, ox, oy, s, 14, 30, 2, 4, GREEN);
                fill(g, ox, oy, s, 18, 31, 2, 3, RED);
                fill(g, ox, oy, s, 22, 30, 2, 4, GREEN);
                outlineBox(g, ox, oy, s, 10, 28, 20, 8);
            }
            case "green_candle" -> {
                // green celebration sash
                fill(g, ox, oy, s, 9, 30, 22, 6, GREEN_DK);
                fill(g, ox, oy, s, 10, 31, 20, 4, GREEN);
                fill(g, ox, oy, s, 18, 31, 4, 4, GREEN_LT);
                outlineBox(g, ox, oy, s, 9, 30, 22, 6);
            }
            case "red_candle_shield" -> {
                // rainy-day blue raincoat
                fill(g, ox, oy, s, 8, 27, 24, 11, BLUE);
                fill(g, ox, oy, s, 9, 28, 22, 9, Color.decode("#3B82F6"));
                fill(g, ox, oy, s, 18, 28, 4, 9, Color.decode("#1E40AF"));
                outlineBox(g, ox, oy, s, 8, 27, 24, 11);
            }
            case "crypto_rocket" -> {
                // astronaut harness straps
                fill(g, ox, oy, s, 12, 26, 4, 10, Color.decode("#9CA3AF"));
                fill(g, ox, oy, s, 24, 26, 4, 10, Color.decode("#9CA3AF"));
                fill(g, ox, oy, s, 12, 30, 16, 3, RED);
                outlineBox(g, ox, oy, s, 12, 26, 16, 10);
            }
            case "silver_sparkle" -> {
                fill(g, ox, oy, s, 10, 30, 20, 6, SILVER_DK);
                fill(g, ox, oy, s, 11, 31, 18, 4, SILVER);
                fill(g, ox, oy, s, 18, 32, 4, 2, Color.WHITE);
                outlineBox(g, ox, oy, s, 10, 30, 20, 6);
            }
            case "golden_trophy" -> {
                // medal sash across chest
                fill(g, ox, oy, s, 8, 26, 24, 4, RED);
                fill(g, ox, oy, s, 9, 27, 22, 2, Color.decode("#F87171"));
            }
            default -> {
            }
        }
    }

    static void paintFront(Graphics2D g, int ox, int oy, int s, Outfit outfit, int phase) {
        if (outfit == null || "default_copper".equals(outfit.id())) {
            return;
        }
        switch (outfit.id()) {
            case "fresh_trader" -> paintFreshTrader(g, ox, oy, s);
            case "chart_reader" -> paintChartReader(g, ox, oy, s);
            case "piggy_bank" -> paintPiggy(g, ox, oy, s);
            case "bullish" -> paintBullish(g, ox, oy, s);
            case "bearish_shield" -> {
                paintBearHood(g, ox, oy, s);
                paintWoodenShield(g, ox, oy, s, false);
            }
            case "green_candle" -> paintGreenCandleHat(g, ox, oy, s, phase);
            case "red_candle_shield" -> paintUmbrellaShield(g, ox, oy, s, phase);
            case "wall_street" -> paintWallStreet(g, ox, oy, s);
            case "crypto_rocket" -> paintRocketFront(g, ox, oy, s, phase);
            case "diamond_hands" -> paintDiamondGloves(g, ox, oy, s, phase);
            case "hodl_wizard" -> paintWizard(g, ox, oy, s, phase);
            case "gold_reserve" -> paintGoldCrown(g, ox, oy, s);
            case "day_trader" -> paintDayTrader(g, ox, oy, s);
            case "portfolio_manager" -> paintBriefcase(g, ox, oy, s);
            case "profit_chef" -> paintChef(g, ox, oy, s);
            case "silver_sparkle" -> paintSilverSparkles(g, ox, oy, s, phase);
            case "lucky_whale" -> paintWhaleHood(g, ox, oy, s);
            case "golden_trophy" -> paintTrophyRibbon(g, ox, oy, s);
            case "market_legend" -> paintLegendFront(g, ox, oy, s, phase);
            default -> {
            }
        }
    }

    // —— individual looks ——

    /** Oversized green reading glasses (real frames + lenses + glint) + blue headband + chart stick. */
    private static void paintFreshTrader(Graphics2D g, int ox, int oy, int s) {
        // headband with knot
        fill(g, ox, oy, s, 11, 7, 18, 4, BLUE);
        fill(g, ox, oy, s, 12, 8, 16, 2, BLUE_LT);
        fill(g, ox, oy, s, 27, 6, 4, 5, Color.decode("#1D4ED8"));
        outlineBox(g, ox, oy, s, 11, 7, 18, 4);

        // glasses — left lens frame
        paintGlassesLens(g, ox, oy, s, 10, 14, 8, 7, GREEN_DK, GREEN_LT);
        // right lens (asym — sits slightly lower, matching Finn's eye)
        paintGlassesLens(g, ox, oy, s, 21, 15, 8, 7, GREEN_DK, GREEN_LT);
        // bridge + temples
        fill(g, ox, oy, s, 18, 17, 3, 2, GREEN_DK);
        fill(g, ox, oy, s, 8, 16, 2, 2, GREEN_DK);
        fill(g, ox, oy, s, 29, 17, 2, 2, GREEN_DK);

        // mini stock-chart wand (line chart going up)
        fill(g, ox, oy, s, 31, 20, 2, 12, BROWN);
        fill(g, ox, oy, s, 30, 28, 4, 2, BROWN_DK);
        // chart bars
        fill(g, ox, oy, s, 33, 26, 2, 4, GREEN);
        fill(g, ox, oy, s, 35, 23, 2, 7, GREEN_LT);
        fill(g, ox, oy, s, 37, 20, 2, 10, GREEN);
        // trend line tip
        fill(g, ox, oy, s, 37, 18, 2, 2, GREEN_LT);
    }

    private static void paintGlassesLens(Graphics2D g, int ox, int oy, int s,
                                         int x, int y, int w, int h, Color frame, Color lens) {
        // outer frame
        fill(g, ox, oy, s, x, y, w, h, frame);
        // inner lens (inset so frame reads as rim, not a solid square)
        fill(g, ox, oy, s, x + 1, y + 1, w - 2, h - 2, lens);
        fill(g, ox, oy, s, x + 2, y + 2, w - 4, h - 4, Color.decode("#BBF7D0"));
        // specular glint
        fill(g, ox, oy, s, x + 2, y + 2, 2, 2, Color.WHITE);
        // bottom shade
        fill(g, ox, oy, s, x + 1, y + h - 2, w - 2, 1, Color.decode("#86EFAC"));
        outlineBox(g, ox, oy, s, x, y, w, h);
    }

    private static void paintChartReader(Graphics2D g, int ox, int oy, int s) {
        // paper visor (accountant shade) with green stripe
        fill(g, ox, oy, s, 8, 6, 24, 3, Color.decode("#F5E6C8"));
        fill(g, ox, oy, s, 7, 8, 26, 3, Color.decode("#E8D4A8"));
        fill(g, ox, oy, s, 8, 9, 24, 1, GREEN);
        outlineBox(g, ox, oy, s, 7, 6, 26, 5);

        // magnifying glass — ring + handle + glass shine (over right eye)
        fill(g, ox, oy, s, 19, 13, 12, 12, WIRE);
        fill(g, ox, oy, s, 20, 14, 10, 10, Color.decode("#1E3A8A"));
        fill(g, ox, oy, s, 21, 15, 8, 8, Color.decode("#93C5FD"));
        fill(g, ox, oy, s, 22, 16, 4, 3, Color.decode("#DBEAFE"));
        fill(g, ox, oy, s, 23, 17, 2, 2, Color.WHITE);
        // handle
        fill(g, ox, oy, s, 28, 23, 3, 10, BROWN_DK);
        fill(g, ox, oy, s, 28, 23, 3, 2, BROWN);
        outlineBox(g, ox, oy, s, 19, 13, 12, 12);
    }

    private static void paintPiggy(Graphics2D g, int ox, int oy, int s) {
        // hood around head
        fill(g, ox, oy, s, 8, 6, 24, 8, PINK);
        fill(g, ox, oy, s, 9, 7, 22, 6, PINK_LT);
        // floppy ears (triangle-ish)
        fill(g, ox, oy, s, 10, 2, 6, 7, PINK_DK);
        fill(g, ox, oy, s, 11, 3, 4, 5, PINK);
        fill(g, ox, oy, s, 12, 4, 2, 3, PINK_LT);
        fill(g, ox, oy, s, 24, 2, 6, 7, PINK_DK);
        fill(g, ox, oy, s, 25, 3, 4, 5, PINK);
        fill(g, ox, oy, s, 26, 4, 2, 3, PINK_LT);
        // snout
        fill(g, ox, oy, s, 16, 23, 8, 5, PINK_DK);
        fill(g, ox, oy, s, 17, 24, 6, 3, PINK);
        fill(g, ox, oy, s, 18, 25, 1, 1, WIRE);
        fill(g, ox, oy, s, 21, 25, 1, 1, WIRE);
        outlineBox(g, ox, oy, s, 8, 6, 24, 8);
    }

    private static void paintBullish(Graphics2D g, int ox, int oy, int s) {
        // red headband
        fill(g, ox, oy, s, 11, 6, 18, 5, RED);
        fill(g, ox, oy, s, 12, 7, 16, 3, Color.decode("#F87171"));
        outlineBox(g, ox, oy, s, 11, 6, 18, 5);
        // curved bull horns (silhouette break)
        fill(g, ox, oy, s, 8, 1, 5, 8, BROWN_DK);
        fill(g, ox, oy, s, 9, 0, 3, 3, BROWN);
        fill(g, ox, oy, s, 7, 2, 2, 3, BROWN_LT);
        fill(g, ox, oy, s, 27, 1, 5, 8, BROWN_DK);
        fill(g, ox, oy, s, 28, 0, 3, 3, BROWN);
        fill(g, ox, oy, s, 31, 2, 2, 3, BROWN_LT);
        // determined brow pixels
        fill(g, ox, oy, s, 12, 14, 4, 1, WIRE);
        fill(g, ox, oy, s, 22, 15, 3, 1, WIRE);
    }

    private static void paintBullArrowBack(Graphics2D g, int ox, int oy, int s) {
        // thick green up-arrow silhouette
        fill(g, ox, oy, s, 31, 8, 4, 16, GREEN_DK);
        fill(g, ox, oy, s, 32, 9, 2, 14, GREEN);
        fill(g, ox, oy, s, 28, 8, 10, 4, GREEN_DK);
        fill(g, ox, oy, s, 29, 9, 8, 2, GREEN_LT);
        fill(g, ox, oy, s, 32, 4, 2, 4, GREEN);
        fill(g, ox, oy, s, 30, 6, 6, 2, GREEN_LT);
    }

    private static void paintBearHood(Graphics2D g, int ox, int oy, int s) {
        fill(g, ox, oy, s, 9, 5, 22, 7, BROWN);
        fill(g, ox, oy, s, 10, 6, 20, 5, Color.decode("#A67C52"));
        // round ears
        fill(g, ox, oy, s, 10, 1, 6, 6, BROWN_DK);
        fill(g, ox, oy, s, 11, 2, 4, 4, BROWN);
        fill(g, ox, oy, s, 12, 3, 2, 2, Color.decode("#D4A574"));
        fill(g, ox, oy, s, 24, 1, 6, 6, BROWN_DK);
        fill(g, ox, oy, s, 25, 2, 4, 4, BROWN);
        fill(g, ox, oy, s, 26, 3, 2, 2, Color.decode("#D4A574"));
        outlineBox(g, ox, oy, s, 9, 5, 22, 7);
    }

    private static void paintWoodenShield(Graphics2D g, int ox, int oy, int s, boolean backPass) {
        int x = backPass ? 1 : 2;
        // round shield with boss + wood grain
        fill(g, ox, oy, s, x, 17, 10, 14, BROWN_DK);
        fill(g, ox, oy, s, x + 1, 18, 8, 12, BROWN_LT);
        fill(g, ox, oy, s, x + 2, 19, 6, 10, Color.decode("#D2B48C"));
        // metal boss
        fill(g, ox, oy, s, x + 3, 22, 4, 4, Color.decode("#9CA3AF"));
        fill(g, ox, oy, s, x + 4, 23, 2, 2, Color.WHITE);
        // wood grain lines
        fill(g, ox, oy, s, x + 2, 20, 6, 1, BROWN);
        fill(g, ox, oy, s, x + 2, 27, 6, 1, BROWN);
        // rim outline
        outlineBox(g, ox, oy, s, x, 17, 10, 14);
        // tiny bear claw mark
        fill(g, ox, oy, s, x + 6, 25, 1, 3, WIRE);
    }

    /**
     * Real OHLC candlestick hat: thin wicks + thick green body + chin strap.
     * Reads as a trading candle, not a green blob.
     */
    private static void paintGreenCandleHat(Graphics2D g, int ox, int oy, int s, int phase) {
        int glow = (phase / 4) % 2;
        // upper wick
        fill(g, ox, oy, s, 19, -2, 2, 5, GREEN_DK);
        fill(g, ox, oy, s, 19, -2 + glow, 2, 1, GREEN_LT);
        // candle body (fat rectangle = bullish candle)
        fill(g, ox, oy, s, 15, 3, 10, 12, GREEN_DK);
        fill(g, ox, oy, s, 16, 4, 8, 10, GREEN);
        fill(g, ox, oy, s, 17, 5, 3, 8, GREEN_LT); // left highlight = volume face
        // lower wick
        fill(g, ox, oy, s, 19, 15, 2, 3, GREEN_DK);
        // strap buckle
        fill(g, ox, oy, s, 12, 8, 3, 2, Color.decode("#9CA3AF"));
        fill(g, ox, oy, s, 25, 8, 3, 2, Color.decode("#9CA3AF"));
        fill(g, ox, oy, s, 10, 9, 20, 2, Color.decode("#6B7280"));
        outlineBox(g, ox, oy, s, 15, 3, 10, 12);
        // tiny "$" on body
        fill(g, ox, oy, s, 19, 7, 2, 1, Color.WHITE);
        fill(g, ox, oy, s, 18, 8, 4, 1, Color.WHITE);
        fill(g, ox, oy, s, 19, 9, 2, 1, Color.WHITE);
        fill(g, ox, oy, s, 18, 10, 4, 1, Color.WHITE);
        fill(g, ox, oy, s, 19, 11, 2, 1, Color.WHITE);
    }

    private static void paintUmbrellaShield(Graphics2D g, int ox, int oy, int s, int phase) {
        // dome umbrella
        fill(g, ox, oy, s, 10, 1, 22, 5, Color.decode("#1E40AF"));
        fill(g, ox, oy, s, 11, 2, 20, 4, BLUE);
        fill(g, ox, oy, s, 12, 3, 18, 2, BLUE_LT);
        // scalloped edge
        for (int i = 0; i < 5; i++) {
            fill(g, ox, oy, s, 11 + i * 4, 5, 3, 2, Color.decode("#1E40AF"));
        }
        // shaft + handle crook
        fill(g, ox, oy, s, 19, 7, 2, 14, Color.decode("#0F172A"));
        fill(g, ox, oy, s, 17, 20, 4, 2, Color.decode("#0F172A"));
        fill(g, ox, oy, s, 16, 19, 2, 2, Color.decode("#0F172A"));
        // falling red candle arrows (risk)
        int fall = (phase / 5) % 4;
        paintTinyRedCandle(g, ox, oy, s, 6, 2 + fall);
        paintTinyRedCandle(g, ox, oy, s, 32, 4 + (fall + 1) % 3);
    }

    private static void paintTinyRedCandle(Graphics2D g, int ox, int oy, int s, int x, int y) {
        fill(g, ox, oy, s, x + 1, y, 1, 2, RED_DK); // wick
        fill(g, ox, oy, s, x, y + 2, 3, 5, RED);
        fill(g, ox, oy, s, x + 1, y + 7, 1, 2, RED_DK);
    }

    private static void paintWallStreet(Graphics2D g, int ox, int oy, int s) {
        // necktie with diagonal stripes
        fill(g, ox, oy, s, 17, 26, 6, 3, NAVY);
        fill(g, ox, oy, s, 18, 28, 4, 10, Color.decode("#1E3A5F"));
        fill(g, ox, oy, s, 19, 29, 2, 8, Color.decode("#25456F"));
        fill(g, ox, oy, s, 18, 31, 4, 1, GOLD_METAL);
        fill(g, ox, oy, s, 18, 34, 4, 1, GOLD_METAL);
        outlineBox(g, ox, oy, s, 18, 28, 4, 10);

        // gold monocle over left eye — ring + chain
        fill(g, ox, oy, s, 10, 14, 9, 9, GOLD_METAL_DK);
        fill(g, ox, oy, s, 11, 15, 7, 7, GOLD_METAL);
        fill(g, ox, oy, s, 12, 16, 5, 5, Color.decode("#DBEAFE"));
        fill(g, ox, oy, s, 13, 17, 2, 2, Color.WHITE);
        fill(g, ox, oy, s, 14, 23, 1, 5, GOLD_METAL);
        fill(g, ox, oy, s, 13, 27, 3, 1, GOLD_METAL);
        outlineBox(g, ox, oy, s, 10, 14, 9, 9);
    }

    private static void paintRocketBack(Graphics2D g, int ox, int oy, int s, int phase) {
        // retro rocket body
        fill(g, ox, oy, s, 28, 10, 10, 18, Color.decode("#B91C1C"));
        fill(g, ox, oy, s, 29, 11, 8, 16, RED);
        fill(g, ox, oy, s, 30, 12, 6, 6, Color.WHITE);
        fill(g, ox, oy, s, 31, 13, 4, 4, RED); // window ring
        fill(g, ox, oy, s, 32, 14, 2, 2, BLUE_LT); // window
        // fins
        fill(g, ox, oy, s, 26, 22, 4, 6, Color.decode("#9CA3AF"));
        fill(g, ox, oy, s, 36, 22, 4, 6, Color.decode("#9CA3AF"));
        // nose cone
        fill(g, ox, oy, s, 30, 7, 6, 4, Color.WHITE);
        fill(g, ox, oy, s, 31, 5, 4, 3, Color.decode("#E5E7EB"));
        fill(g, ox, oy, s, 32, 3, 2, 3, Color.WHITE);
        outlineBox(g, ox, oy, s, 28, 10, 10, 18);
        int flame = (phase / 3) % 3;
        fill(g, ox, oy, s, 30, 28 + flame, 6, 4, Color.decode("#F97316"));
        fill(g, ox, oy, s, 31, 30 + flame, 4, 3, Color.decode("#FDE047"));
        fill(g, ox, oy, s, 32, 32 + flame, 2, 2, Color.WHITE);
    }

    private static void paintRocketFront(Graphics2D g, int ox, int oy, int s, int phase) {
        // buckle on chest
        fill(g, ox, oy, s, 17, 28, 6, 4, Color.decode("#9CA3AF"));
        fill(g, ox, oy, s, 18, 29, 4, 2, Color.WHITE);
        if ((phase / 3) % 2 == 0) {
            fill(g, ox, oy, s, 33, 8, 2, 2, Color.decode("#FDE047"));
        }
    }

    private static void paintDiamondGloves(Graphics2D g, int ox, int oy, int s, int phase) {
        // faceted diamond mittens (left)
        fill(g, ox, oy, s, 2, 20, 10, 10, Color.decode("#0284C7"));
        fill(g, ox, oy, s, 3, 21, 8, 8, Color.decode("#38BDF8"));
        fill(g, ox, oy, s, 4, 22, 3, 3, Color.decode("#E0F2FE"));
        fill(g, ox, oy, s, 7, 24, 3, 3, Color.decode("#0EA5E9"));
        fill(g, ox, oy, s, 5, 23, 2, 2, Color.WHITE);
        // facet lines
        fill(g, ox, oy, s, 3, 25, 8, 1, Color.decode("#0369A1"));
        outlineBox(g, ox, oy, s, 2, 20, 10, 10);
        // right
        fill(g, ox, oy, s, 28, 20, 10, 10, Color.decode("#0284C7"));
        fill(g, ox, oy, s, 29, 21, 8, 8, Color.decode("#38BDF8"));
        fill(g, ox, oy, s, 30, 22, 3, 3, Color.decode("#E0F2FE"));
        fill(g, ox, oy, s, 33, 24, 3, 3, Color.decode("#0EA5E9"));
        fill(g, ox, oy, s, 31, 23, 2, 2, Color.WHITE);
        fill(g, ox, oy, s, 29, 25, 8, 1, Color.decode("#0369A1"));
        outlineBox(g, ox, oy, s, 28, 20, 10, 10);
        // sparkle twinkle
        if ((phase / 5) % 2 == 0) {
            fill(g, ox, oy, s, 6, 19, 2, 2, Color.WHITE);
            fill(g, ox, oy, s, 34, 19, 2, 2, Color.WHITE);
        }
    }

    private static void paintWizardCapeBack(Graphics2D g, int ox, int oy, int s) {
        fill(g, ox, oy, s, 2, 18, 8, 16, PURPLE);
        fill(g, ox, oy, s, 30, 18, 8, 16, PURPLE);
        fill(g, ox, oy, s, 3, 19, 6, 14, Color.decode("#7E22CE"));
        fill(g, ox, oy, s, 31, 19, 6, 14, Color.decode("#7E22CE"));
    }

    private static void paintWizard(Graphics2D g, int ox, int oy, int s, int phase) {
        // tall pointed hat with brim + stars
        fill(g, ox, oy, s, 12, 8, 16, 4, PURPLE); // brim
        fill(g, ox, oy, s, 14, -2, 12, 12, PURPLE);
        fill(g, ox, oy, s, 15, -1, 10, 10, Color.decode("#7E22CE"));
        fill(g, ox, oy, s, 17, -4, 6, 4, PURPLE); // tip lean
        fill(g, ox, oy, s, 18, -6, 4, 3, PURPLE_LT);
        fill(g, ox, oy, s, 19, -8, 2, 3, GOLD_METAL); // tip jewel
        // stars
        fill(g, ox, oy, s, 16, 1, 2, 2, GOLD_METAL);
        fill(g, ox, oy, s, 22, 3, 2, 2, GOLD_METAL);
        fill(g, ox, oy, s, 18, 5, 2, 2, Color.WHITE);
        outlineBox(g, ox, oy, s, 14, -2, 12, 12);

        // crystal wand
        fill(g, ox, oy, s, 32, 8, 2, 18, BROWN);
        fill(g, ox, oy, s, 31, 6, 4, 4, Color.decode("#67E8F9"));
        fill(g, ox, oy, s, 30, 5, 6, 2, Color.decode("#A5F3FC"));
        fill(g, ox, oy, s, 32, 7, 2, 2, Color.WHITE);
        if ((phase / 4) % 2 == 0) {
            fill(g, ox, oy, s, 34, 4, 2, 2, Color.decode("#FDE68A"));
            fill(g, ox, oy, s, 29, 3, 2, 2, Color.decode("#FDE68A"));
        }
    }

    private static void paintGoldCrown(Graphics2D g, int ox, int oy, int s) {
        fill(g, ox, oy, s, 12, 2, 16, 6, GOLD_METAL_DK);
        fill(g, ox, oy, s, 13, 3, 14, 4, GOLD_METAL);
        // points
        fill(g, ox, oy, s, 13, 0, 3, 4, GOLD_METAL);
        fill(g, ox, oy, s, 18, -1, 4, 5, GOLD_METAL);
        fill(g, ox, oy, s, 24, 0, 3, 4, GOLD_METAL);
        fill(g, ox, oy, s, 19, 1, 2, 2, RED);
        fill(g, ox, oy, s, 14, 3, 2, 2, Color.decode("#60A5FA"));
        fill(g, ox, oy, s, 24, 3, 2, 2, GREEN);
        // highlight
        fill(g, ox, oy, s, 14, 4, 4, 1, Color.WHITE);
        outlineBox(g, ox, oy, s, 12, 2, 16, 6);
    }

    private static void paintDayTrader(Graphics2D g, int ox, int oy, int s) {
        // thug-life shades with chrome bridge
        fill(g, ox, oy, s, 10, 14, 20, 6, WIRE);
        fill(g, ox, oy, s, 11, 15, 8, 4, Color.decode("#111827"));
        fill(g, ox, oy, s, 21, 15, 8, 4, Color.decode("#111827"));
        fill(g, ox, oy, s, 12, 16, 3, 1, Color.decode("#4B5563"));
        fill(g, ox, oy, s, 22, 16, 3, 1, Color.decode("#4B5563"));
        fill(g, ox, oy, s, 19, 16, 2, 2, Color.decode("#6B7280"));
        outlineBox(g, ox, oy, s, 10, 14, 20, 6);
        // smartwatch with green tick
        fill(g, ox, oy, s, 3, 24, 7, 6, WIRE);
        fill(g, ox, oy, s, 4, 25, 5, 4, Color.decode("#111827"));
        fill(g, ox, oy, s, 5, 26, 3, 2, GREEN);
        fill(g, ox, oy, s, 5, 26, 1, 1, Color.WHITE);
        outlineBox(g, ox, oy, s, 3, 24, 7, 6);
    }

    private static void paintBriefcase(Graphics2D g, int ox, int oy, int s) {
        fill(g, ox, oy, s, 27, 20, 12, 10, BROWN_DK);
        fill(g, ox, oy, s, 28, 21, 10, 8, BROWN);
        fill(g, ox, oy, s, 29, 22, 8, 6, Color.decode("#A67C52"));
        // handle
        fill(g, ox, oy, s, 30, 18, 6, 3, WIRE);
        fill(g, ox, oy, s, 31, 19, 4, 1, BROWN_LT);
        // glowing $ sticker
        fill(g, ox, oy, s, 31, 24, 5, 5, GREEN_DK);
        fill(g, ox, oy, s, 32, 25, 3, 3, GREEN);
        fill(g, ox, oy, s, 33, 26, 1, 1, Color.WHITE);
        outlineBox(g, ox, oy, s, 27, 20, 12, 10);
    }

    private static void paintChef(Graphics2D g, int ox, int oy, int s) {
        // puffy toque (stacked puffs)
        fill(g, ox, oy, s, 13, 2, 14, 4, Color.WHITE);
        fill(g, ox, oy, s, 14, -2, 12, 6, Color.WHITE);
        fill(g, ox, oy, s, 15, -4, 10, 4, Color.decode("#F9FAFB"));
        fill(g, ox, oy, s, 16, 6, 8, 3, Color.decode("#E5E7EB"));
        fill(g, ox, oy, s, 15, 0, 3, 2, Color.decode("#E5E7EB")); // fold shade
        outlineBox(g, ox, oy, s, 14, -2, 12, 10);
        // golden spatula
        fill(g, ox, oy, s, 31, 12, 2, 16, GOLD_METAL_DK);
        fill(g, ox, oy, s, 28, 10, 8, 5, GOLD_METAL);
        fill(g, ox, oy, s, 29, 11, 6, 3, Color.decode("#FDE68A"));
        fill(g, ox, oy, s, 30, 12, 4, 1, Color.WHITE);
        outlineBox(g, ox, oy, s, 28, 10, 8, 5);
    }

    private static void paintSilverSparkles(Graphics2D g, int ox, int oy, int s, int phase) {
        Color[] spark = {Color.WHITE, SILVER_HI, Color.decode("#F0F9FF")};
        for (int i = 0; i < 8; i++) {
            int x = 6 + (i * 4 + phase / 2) % 28;
            int y = 2 + (i * 5 + phase / 3) % 12;
            fill(g, ox, oy, s, x, y, 2, 2, spark[i % spark.length]);
            if (i % 2 == 0) {
                fill(g, ox, oy, s, x + 1, y - 1, 1, 1, Color.WHITE);
            }
        }
    }

    private static void paintWhaleHood(Graphics2D g, int ox, int oy, int s) {
        // whale-tail cap (flukes readable)
        fill(g, ox, oy, s, 12, 2, 16, 8, Color.decode("#0284C7"));
        fill(g, ox, oy, s, 13, 3, 14, 6, Color.decode("#0EA5E9"));
        // left fluke
        fill(g, ox, oy, s, 8, 0, 8, 6, Color.decode("#0369A1"));
        fill(g, ox, oy, s, 9, 1, 6, 4, Color.decode("#38BDF8"));
        fill(g, ox, oy, s, 6, 2, 4, 3, Color.decode("#0284C7"));
        // right fluke
        fill(g, ox, oy, s, 24, 0, 8, 6, Color.decode("#0369A1"));
        fill(g, ox, oy, s, 25, 1, 6, 4, Color.decode("#38BDF8"));
        fill(g, ox, oy, s, 30, 2, 4, 3, Color.decode("#0284C7"));
        // eye spot on hood
        fill(g, ox, oy, s, 18, 5, 3, 3, Color.WHITE);
        fill(g, ox, oy, s, 19, 6, 1, 1, WIRE);
        outlineBox(g, ox, oy, s, 12, 2, 16, 8);
    }

    private static void paintTrophyCup(Graphics2D g, int ox, int oy, int s) {
        // cup bowl
        fill(g, ox, oy, s, 8, 26, 24, 4, GOLD_METAL_DK);
        fill(g, ox, oy, s, 10, 28, 20, 10, GOLD_METAL);
        fill(g, ox, oy, s, 11, 29, 18, 8, Color.decode("#FDE68A"));
        // handles
        fill(g, ox, oy, s, 6, 30, 4, 6, GOLD_METAL_DK);
        fill(g, ox, oy, s, 30, 30, 4, 6, GOLD_METAL_DK);
        // stem + base
        fill(g, ox, oy, s, 17, 38, 6, 3, GOLD_METAL_DK);
        fill(g, ox, oy, s, 12, 40, 16, 3, GOLD_METAL);
        fill(g, ox, oy, s, 13, 41, 14, 1, Color.WHITE);
        outlineBox(g, ox, oy, s, 10, 28, 20, 10);
    }

    private static void paintTrophyRibbon(Graphics2D g, int ox, int oy, int s) {
        // 1st place badge
        fill(g, ox, oy, s, 15, 24, 10, 10, RED);
        fill(g, ox, oy, s, 16, 25, 8, 8, Color.decode("#F87171"));
        fill(g, ox, oy, s, 17, 26, 6, 6, GOLD_METAL);
        fill(g, ox, oy, s, 19, 28, 2, 3, Color.WHITE); // "1"
        // ribbon tails
        fill(g, ox, oy, s, 14, 32, 4, 6, RED_DK);
        fill(g, ox, oy, s, 22, 32, 4, 6, RED_DK);
        outlineBox(g, ox, oy, s, 15, 24, 10, 10);
    }

    private static void paintLegendCapeBack(Graphics2D g, int ox, int oy, int s) {
        fill(g, ox, oy, s, 1, 14, 10, 22, RED_DK);
        fill(g, ox, oy, s, 2, 15, 8, 20, RED);
        fill(g, ox, oy, s, 29, 14, 10, 22, RED_DK);
        fill(g, ox, oy, s, 30, 15, 8, 20, RED);
        // ermine collar
        fill(g, ox, oy, s, 1, 14, 10, 4, Color.WHITE);
        fill(g, ox, oy, s, 29, 14, 10, 4, Color.WHITE);
        fill(g, ox, oy, s, 3, 15, 2, 2, WIRE);
        fill(g, ox, oy, s, 7, 16, 2, 2, WIRE);
        fill(g, ox, oy, s, 31, 15, 2, 2, WIRE);
        fill(g, ox, oy, s, 35, 16, 2, 2, WIRE);
    }

    private static void paintLegendFront(Graphics2D g, int ox, int oy, int s, int phase) {
        // dollar-star brooch
        fill(g, ox, oy, s, 16, 12, 8, 8, GOLD_METAL_DK);
        fill(g, ox, oy, s, 17, 13, 6, 6, GOLD_METAL);
        fill(g, ox, oy, s, 19, 14, 2, 4, GREEN);
        fill(g, ox, oy, s, 18, 15, 4, 1, GREEN);
        fill(g, ox, oy, s, 18, 17, 4, 1, GREEN);
        fill(g, ox, oy, s, 19, 13, 2, 1, Color.WHITE);
        outlineBox(g, ox, oy, s, 16, 12, 8, 8);
        // halo sparkles
        for (int i = 0; i < 10; i++) {
            double rad = Math.toRadians(i * 36 + phase * 4);
            int x = 19 + (int) (Math.cos(rad) * 17);
            int y = 16 + (int) (Math.sin(rad) * 14);
            fill(g, ox, oy, s, x, y, 2, 2, i % 2 == 0 ? Color.decode("#FDE68A") : Color.WHITE);
        }
    }

    // —— helpers ——

    static Color bodyFace(Outfit outfit) {
        if (outfit == null) {
            return FACE;
        }
        return switch (outfit.id()) {
            case "silver_sparkle" -> SILVER_HI;
            case "gold_reserve", "golden_trophy", "market_legend" -> FACE_HI;
            default -> FACE;
        };
    }

    static Color bodyRim(Outfit outfit) {
        if (outfit == null) {
            return GOLD_DK;
        }
        return switch (outfit.id()) {
            case "silver_sparkle" -> SILVER_DK;
            case "gold_reserve", "golden_trophy" -> Color.decode("#A67C00");
            default -> GOLD_DK;
        };
    }

    static Color bodyGold(Outfit outfit) {
        if (outfit == null) {
            return GOLD;
        }
        return switch (outfit.id()) {
            case "silver_sparkle" -> SILVER;
            case "default_copper" -> Color.decode("#C9853A");
            default -> GOLD;
        };
    }

    private static void fill(Graphics2D g, int ox, int oy, int s, int x, int y, int w, int h, Color c) {
        g.setColor(c);
        g.fillRect(ox + x * s, oy + y * s, w * s, h * s);
    }

    private static void outlineBox(Graphics2D g, int ox, int oy, int s, int x, int y, int w, int h) {
        g.setColor(WIRE);
        // top / bottom
        g.fillRect(ox + x * s, oy + y * s, w * s, s);
        g.fillRect(ox + x * s, oy + (y + h - 1) * s, w * s, s);
        // left / right
        g.fillRect(ox + x * s, oy + y * s, s, h * s);
        g.fillRect(ox + (x + w - 1) * s, oy + y * s, s, h * s);
    }
}
