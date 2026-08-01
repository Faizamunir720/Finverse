package com.mycompany.finverse.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;

/**
 * Unit teachers on the Vault Trail — fine-pixel Y2K full-bodies (24×32 grid).
 * Each teacher has a distinct face, outfit shading, stacked accessories, and a
 * lesson prop (jar, chart, share slip…) so personality reads before the label.
 */
public final class PixelBuddy {
    public enum Silhouette { SHIRT, DRESS, HOODIE, OVERALLS, JACKET }
    public enum Expression { SMILE, WINK, GASP, SLEEPY, DETERMINED, BLUSH }
    public enum Primary {
        NONE, GLASSES, CAP, HEADPHONES, BACKPACK, SCARF, BANDANA, FLOWER,
        EARMUFFS, BEANIE, VISOR, CROWN, HOOD
    }
    public enum Secondary { NONE, EARRINGS, STAR, FRECKLES, WATCH }
    /** Lesson-host gestures synced to progress (trail map stays IDLE). */
    public enum Gesture { IDLE, NOD, POINT, CELEBRATE, SHAKE, CHEER }

    /** Art grid size (finer than the old 14×20). */
    public static final int GRID_W = 24;
    public static final int GRID_H = 32;

    public record Spec(
            int unitId,
            String code,
            String label,
            String vibe,
            Silhouette sil,
            Expression expr,
            Color skin,
            Color hair,
            Color top,
            Color bottom,
            Color shoe,
            Color accent,
            Primary primary,
            Secondary secondary,
            boolean faceAway
    ) {}

    private static final Color OUT = FinverseTheme.TEXT_PRIMARY;
    private static final Color LOCK = new Color(59, 51, 85, 140);
    private static final Color SKIN_L = Color.decode("#F6D4B8");
    private static final Color SKIN_M = Color.decode("#E0A87A");
    private static final Color SKIN_T = Color.decode("#C68642");
    private static final Color SKIN_D = Color.decode("#8D5524");
    private static final Color SKIN_D2 = Color.decode("#5C3A21");
    private static final Color EYE_W = Color.WHITE;

    private PixelBuddy() {}

    /**
     * One-word recurring personality for units 1–5 — colors dialogue + gesture feel.
     */
    public static String traitWord(int unitId) {
        return switch (unitId) {
            case 1 -> "cheerful";
            case 2 -> "no-nonsense";
            case 3 -> "playful";
            case 4 -> "brave";
            case 5 -> "calm";
            default -> null;
        };
    }

    /**
     * Short character backstory shown when a unit opens — Duo-style cast lore
     * so each host feels like a recurring person, not a random sprite.
     */
    public static String lore(int unitId) {
        return switch (unitId) {
            case 1 -> "Ms. Jar kept the vault keys for years. She cheers every first deposit "
                    + "like it's opening night — because for her, it is.";
            case 2 -> "Coach Slice refuses fluff. Ownership first, trades later. "
                    + "If you can't explain the slice, you don't buy the pizza.";
            case 3 -> "Professor Square treats the market like a town square — "
                    + "noisy, human, and never personal when prices wiggle.";
            case 4 -> "Captain First-Buy once froze on a tiny trade. Now they teach "
                    + "brave small buys: two shares beat zero forever.";
            case 5 -> "Weather Kid reads price the way sailors read wind — "
                    + "up, down, sideways. Panic is optional; noticing isn't.";
            case 6 -> "Coach Spread lost a vault to one jar years ago. "
                    + "They won't let you make the same mistake.";
            case 7 -> "Ms. Line draws price like a storyboard — left is yesterday, "
                    + "right is today. She hates one-page judgments.";
            case 8 -> "Calm Dip wears the raincoat so you don't have to. "
                    + "A short fall is weather; context decides if it's a storm.";
            case 9 -> "Planner Pip writes the rule while calm — stop-loss and limits "
                    + "are love letters to Future You.";
            case 10 -> "Scout Echo watches without spending. Curiosity is free; "
                    + "pressure is optional.";
            case 11 -> "Ticket Theo tastes options like samples — tiny tickets, "
                    + "big lessons, never the whole meal.";
            case 12 -> "Sage Room taught Finn the word concentration. "
                    + "They measure the ride, not just the finish line.";
            default -> "A Vault Crew host is waiting with a lesson.";
        };
    }

    /** Teacher display name from vibe ("Ms. Jar · …" → "Ms. Jar"). */
    public static String hostName(Spec spec) {
        if (spec == null || spec.vibe() == null) {
            return "Host";
        }
        int cut = spec.vibe().indexOf('·');
        return cut > 0 ? spec.vibe().substring(0, cut).trim() : spec.vibe();
    }

    /**
     * Earlier guardian who briefly cameos in a later thematically related unit.
     * e.g. chart host (7) reappears in "Reading the Room" (12).
     */
    public static Integer cameoUnitId(int unitId) {
        return switch (unitId) {
            case 6 -> 1;  // jars ← vault
            case 8 -> 5;  // weather a dip ← wiggle
            case 12 -> 7; // reading the room ← reading the chart
            default -> null;
        };
    }

    public static Spec forUnit(int unitId) {
        return switch (unitId) {
            case 1 -> new Spec(1, "vault", "Open your vault",
                    "Ms. Jar · teaches cash-in-the-vault",
                    Silhouette.SHIRT, Expression.SMILE,
                    SKIN_L, Color.decode("#6B4A2E"), Color.decode("#5EC4A0"), Color.decode("#8A90A0"),
                    Color.decode("#5B8DEF"), FinverseTheme.ACCENT_GOLD, Primary.GLASSES, Secondary.WATCH, false);
            case 2 -> new Spec(2, "worth", "Company worth",
                    "Coach Slice · ownership before trading",
                    Silhouette.HOODIE, Expression.DETERMINED,
                    SKIN_L, Color.decode("#F5A3C0"), Color.decode("#F5A3C0"), Color.decode("#8A90A0"),
                    Color.decode("#3B3355"), Color.decode("#F5A3C0"), Primary.HOOD, Secondary.NONE, false);
            case 3 -> new Spec(3, "market", "Meet the market",
                    "Professor Square · buyers & sellers meet",
                    Silhouette.DRESS, Expression.WINK,
                    SKIN_M, Color.decode("#6B4A2E"), Color.decode("#C9B6E8"), Color.decode("#C9B6E8"),
                    Color.decode("#EE6FA0"), Color.decode("#EE6FA0"), Primary.EARMUFFS, Secondary.EARRINGS, false);
            case 4 -> new Spec(4, "share", "First share",
                    "Captain First-Buy · brave tiny trades",
                    Silhouette.SHIRT, Expression.SMILE,
                    SKIN_D, Color.decode("#2B1A12"), Color.decode("#A8D4F0"), Color.decode("#8A90A0"),
                    Color.decode("#3B5F8A"), FinverseTheme.ACCENT_GOLD, Primary.CAP, Secondary.STAR, false);
            case 5 -> new Spec(5, "wiggle", "Up down sideways",
                    "Weather Kid · prices wiggle, you're ok",
                    Silhouette.SHIRT, Expression.SMILE,
                    SKIN_L, Color.decode("#3D7A4A"), Color.decode("#FCE18A"), Color.decode("#8A90A0"),
                    Color.decode("#9B6BDB"), Color.decode("#5EC4A0"), Primary.SCARF, Secondary.NONE, false);
            case 6 -> new Spec(6, "jars", "One jar rule",
                    "Coach Spread · don't put all coins in one",
                    Silhouette.OVERALLS, Expression.DETERMINED,
                    SKIN_L, Color.decode("#E85A4F"), Color.decode("#5EC4A0"), Color.decode("#F7B8D0"),
                    Color.decode("#8B5E3C"), Color.decode("#5C4A8A"), Primary.NONE, Secondary.FRECKLES, false);
            case 7 -> new Spec(7, "chart", "Reading the chart",
                    "Ms. Line · story of price over time",
                    Silhouette.SHIRT, Expression.SMILE,
                    SKIN_M, Color.decode("#7B5EA7"), Color.decode("#F4A261"), Color.decode("#C9B6E8"),
                    Color.decode("#3B3355"), Color.decode("#7B5EA7"), Primary.GLASSES, Secondary.NONE, false);
            case 8 -> new Spec(8, "dip", "Weather a dip",
                    "Calm Dip · raincoat on, still standing",
                    Silhouette.JACKET, Expression.SLEEPY,
                    SKIN_D2, Color.decode("#6B7280"), Color.decode("#AFCBEA"), Color.decode("#9CA3AF"),
                    Color.decode("#3B3355"), Color.decode("#6B7280"), Primary.BEANIE, Secondary.NONE, false);
            case 9 -> new Spec(9, "plan", "Plan before panic",
                    "Planner Pip · stop-loss before the scare",
                    Silhouette.DRESS, Expression.GASP,
                    SKIN_L, Color.decode("#EE6FA0"), Color.decode("#8FE3C0"), Color.decode("#F7B8D0"),
                    Color.decode("#3B5F8A"), Color.decode("#EE6FA0"), Primary.NONE, Secondary.EARRINGS, false);
            case 10 -> new Spec(10, "watch", "Keeping an eye out",
                    "Scout Echo · watchlist without spending",
                    Silhouette.SHIRT, Expression.DETERMINED,
                    SKIN_T, Color.decode("#4A3728"), Color.decode("#AFCBEA"), Color.decode("#8A90A0"),
                    Color.decode("#9B6BDB"), Color.decode("#4A3728"), Primary.HEADPHONES, Secondary.NONE, true);
            case 11 -> new Spec(11, "option", "Betting direction",
                    "Ticket Theo · tiny direction practice",
                    Silhouette.SHIRT, Expression.DETERMINED,
                    SKIN_D, Color.decode("#1A1A1A"), Color.decode("#F4A261"), Color.decode("#8A90A0"),
                    Color.decode("#9B6BDB"), Color.decode("#1A1A1A"), Primary.VISOR, Secondary.NONE, false);
            case 12 -> new Spec(12, "room", "Reading the room",
                    "Sage Room · concentration & calm labels",
                    Silhouette.SHIRT, Expression.BLUSH,
                    SKIN_D2, Color.decode("#2B1A12"), Color.decode("#C9B6E8"), Color.decode("#8A90A0"),
                    Color.decode("#3B3355"), Color.decode("#8FE3C0"), Primary.CAP, Secondary.STAR, false);
            default -> forUnit(1);
        };
    }

    public static Spec[] events() {
        return new Spec[] {
                new Spec(0, "bond", "Bond buddy", "Flavor", Silhouette.SHIRT, Expression.SMILE,
                        SKIN_D, Color.decode("#5C4A8A"), Color.decode("#F4A261"), Color.decode("#C9B6E8"),
                        Color.decode("#5C4A8A"), Color.decode("#5C4A8A"), Primary.CAP, Secondary.NONE, false),
                new Spec(0, "etf", "ETF explorer", "Flavor", Silhouette.DRESS, Expression.WINK,
                        SKIN_L, Color.decode("#1A1A1A"), Color.decode("#AFCBEA"), Color.decode("#8A90A0"),
                        Color.decode("#3B3355"), Color.decode("#AFCBEA"), Primary.HEADPHONES, Secondary.NONE, false),
                new Spec(0, "divdame", "Dividend dame", "Flavor", Silhouette.DRESS, Expression.SMILE,
                        SKIN_L, Color.decode("#F7B8D0"), Color.decode("#F7B8D0"), Color.decode("#C9B6E8"),
                        Color.decode("#EE6FA0"), Color.decode("#EE6FA0"), Primary.FLOWER, Secondary.EARRINGS, false),
                new Spec(0, "index", "Index fund idol", "Flavor", Silhouette.OVERALLS, Expression.DETERMINED,
                        SKIN_M, Color.decode("#6B4A2E"), Color.decode("#5EC4A0"), Color.decode("#5C4A8A"),
                        Color.decode("#3B3355"), Color.decode("#5C4A8A"), Primary.NONE, Secondary.FRECKLES, false),
                new Spec(0, "crypto", "Crypto skeptic", "Flavor", Silhouette.HOODIE, Expression.GASP,
                        SKIN_T, Color.decode("#3D7A4A"), Color.decode("#F4978E"), Color.decode("#8FE3C0"),
                        Color.decode("#3B3355"), Color.decode("#3D7A4A"), Primary.BEANIE, Secondary.NONE, false),
                new Spec(0, "holiday", "Market holiday", "Flavor", Silhouette.DRESS, Expression.SMILE,
                        SKIN_L, Color.decode("#FCE18A"), Color.decode("#F7B8D0"), Color.decode("#FCE18A"),
                        Color.decode("#EE6FA0"), Color.decode("#FCE18A"), Primary.FLOWER, Secondary.EARRINGS, false),
                new Spec(0, "bull", "Bull run day", "Flavor", Silhouette.SHIRT, Expression.DETERMINED,
                        SKIN_M, Color.decode("#9CA3AF"), Color.decode("#AFCBEA"), Color.decode("#8A90A0"),
                        Color.decode("#3B3355"), FinverseTheme.ACCENT_GOLD, Primary.CROWN, Secondary.STAR, false),
                new Spec(0, "crash", "Crash course", "Flavor", Silhouette.JACKET, Expression.GASP,
                        SKIN_D, Color.decode("#E85A4F"), Color.decode("#F4978E"), Color.decode("#8A90A0"),
                        Color.decode("#3B3355"), Color.decode("#6B7280"), Primary.BANDANA, Secondary.NONE, false),
                new Spec(0, "divday", "Dividend day", "Flavor", Silhouette.SHIRT, Expression.WINK,
                        SKIN_M, Color.decode("#EE6FA0"), Color.decode("#FCE18A"), Color.decode("#F7B8D0"),
                        Color.decode("#EE6FA0"), Color.decode("#EE6FA0"), Primary.GLASSES, Secondary.STAR, false),
                new Spec(0, "tax", "Tax season", "Flavor", Silhouette.SHIRT, Expression.SLEEPY,
                        SKIN_L, Color.decode("#5C4A8A"), Color.decode("#C9B6E8"), Color.decode("#8A90A0"),
                        Color.decode("#5C4A8A"), Color.decode("#5C4A8A"), Primary.VISOR, Secondary.WATCH, false),
        };
    }

    public static Spec eventOfTheDay() {
        Spec[] e = events();
        return e[Math.floorMod(LocalDate.now().getDayOfYear(), e.length)];
    }

    public static Spec eventByIndex(int i) {
        Spec[] e = events();
        return e[Math.floorMod(i, e.length)];
    }

    public static void paintUnit(Graphics2D g2, int unitId, int cx, int cy, int scale, boolean locked) {
        paint(g2, forUnit(unitId), cx, cy, scale, locked, 0, Gesture.IDLE);
    }

    public static void paintUnit(Graphics2D g2, int unitId, int cx, int cy, int scale, boolean locked, int phase) {
        paint(g2, forUnit(unitId), cx, cy, scale, locked, phase, Gesture.IDLE);
    }

    public static void paint(Graphics2D g2, Spec spec, int cx, int cy, int scale, boolean locked) {
        paint(g2, spec, cx, cy, scale, locked, 0, Gesture.IDLE);
    }

    public static void paint(Graphics2D g2, Spec spec, int cx, int cy, int scale, boolean locked, int phase) {
        paint(g2, spec, cx, cy, scale, locked, phase, Gesture.IDLE);
    }

    public static void paint(Graphics2D g2, Spec spec, int cx, int cy, int scale, boolean locked,
                             int phase, Gesture gesture) {
        Graphics2D g = (Graphics2D) g2.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int s = Math.max(2, scale);
        int lean = switch (spec.expr()) {
            case WINK -> 1;
            case GASP -> -1;
            case DETERMINED -> 0;
            default -> 0;
        };
        if (gesture == Gesture.NOD) {
            lean += (phase / 4) % 2 == 0 ? 1 : -1;
        }
        if (gesture == Gesture.SHAKE) {
            lean += ((phase / 2) % 2 == 0) ? 2 : -2;
        }
        int breath = (int) (Math.sin(phase * 0.14 + spec.code().hashCode() * 0.7) * 2);
        if (gesture == Gesture.CELEBRATE || gesture == Gesture.CHEER) {
            breath -= Math.abs((phase / 3) % 4 - 2) * 2;
        }
        int ox = cx - (GRID_W / 2) * s + lean * s;
        int oy = cy - (GRID_H / 2) * s + breath;
        boolean blink = ((phase + Math.abs(spec.code().hashCode())) % 100) < 6;

        // soft outline underlayer
        paintSilhouetteOutline(g, ox, oy, s);
        paintLegs(g, ox, oy, s, spec);
        paintTorso(g, ox, oy, s, spec);
        paintArmsAndHands(g, ox, oy, s, spec, phase, gesture);
        if (spec.primary() == Primary.BACKPACK) paintBackpack(g, ox, oy, s, spec.accent());
        // Emotion overlay for quiz reactions (Duolingo-style outcome faces)
        Expression face = spec.expr();
        if (gesture == Gesture.SHAKE) {
            face = Expression.GASP;
        } else if (gesture == Gesture.CHEER || gesture == Gesture.CELEBRATE) {
            face = Expression.BLUSH;
        } else if (gesture == Gesture.NOD) {
            face = Expression.SMILE;
        }
        paintHead(g, ox, oy, s, withExpr(spec, face), blink, phase);
        paintTeacherProp(g, ox, oy, s, spec, phase);
        if (gesture == Gesture.CHEER || gesture == Gesture.CELEBRATE) {
            // sparkle reward layer
            int sp = (phase / 3) % 3;
            px(g, ox, oy, s, 2 + sp, 2, 1, 1, FinverseTheme.ACCENT_GOLD);
            px(g, ox, oy, s, 20 - sp, 4, 1, 1, FinverseTheme.ACCENT_GOLD);
            px(g, ox, oy, s, 11, 0 + sp, 1, 1, Color.WHITE);
        }
        if (gesture == Gesture.SHAKE) {
            // sweat / oops mark
            px(g, ox, oy, s, 18, 4, 1, 2, FinverseTheme.ACCENT_INFO);
            px(g, ox, oy, s, 4, 5, 2, 1, FinverseTheme.ACCENT_LOSS);
        }

        if (locked) {
            g.setColor(LOCK);
            g.fillRect(ox, oy, GRID_W * s, GRID_H * s);
            px(g, ox, oy, s, 10, 14, 4, 3, Color.WHITE);
            px(g, ox, oy, s, 11, 12, 2, 2, Color.WHITE);
            px(g, ox, oy, s, 11, 15, 2, 1, OUT);
        }
        g.dispose();
    }

    private static Spec withExpr(Spec s, Expression expr) {
        return new Spec(s.unitId(), s.code(), s.label(), s.vibe(), s.sil(), expr,
                s.skin(), s.hair(), s.top(), s.bottom(), s.shoe(), s.accent(),
                s.primary(), s.secondary(), s.faceAway());
    }

    private static void paintSilhouetteOutline(Graphics2D g, int ox, int oy, int s) {
        px(g, ox, oy, s, 6, 2, 12, 10, OUT);
        px(g, ox, oy, s, 5, 11, 14, 12, OUT);
        px(g, ox, oy, s, 7, 23, 4, 7, OUT);
        px(g, ox, oy, s, 13, 23, 4, 7, OUT);
    }

    private static void paintLegs(Graphics2D g, int ox, int oy, int s, Spec spec) {
        Color pant = spec.bottom();
        px(g, ox, oy, s, 8, 23, 3, 5, pant);
        px(g, ox, oy, s, 13, 23, 3, 5, pant);
        px(g, ox, oy, s, 8, 24, 3, 2, lighten(pant));
        px(g, ox, oy, s, 13, 24, 3, 2, lighten(pant));
        // shoes with sole
        px(g, ox, oy, s, 7, 28, 5, 3, spec.shoe());
        px(g, ox, oy, s, 12, 28, 5, 3, spec.shoe());
        px(g, ox, oy, s, 7, 30, 5, 1, darken(spec.shoe()));
        px(g, ox, oy, s, 12, 30, 5, 1, darken(spec.shoe()));
        px(g, ox, oy, s, 8, 28, 2, 1, lighten(spec.shoe()));
        px(g, ox, oy, s, 13, 28, 2, 1, lighten(spec.shoe()));
    }

    private static void paintTorso(Graphics2D g, int ox, int oy, int s, Spec spec) {
        switch (spec.sil()) {
            case DRESS -> {
                px(g, ox, oy, s, 7, 12, 10, 10, spec.top());
                px(g, ox, oy, s, 5, 18, 14, 5, spec.top());
                px(g, ox, oy, s, 8, 13, 8, 3, lighten(spec.top()));
                px(g, ox, oy, s, 9, 16, 6, 1, darken(spec.top())); // belt line
                px(g, ox, oy, s, 6, 20, 2, 2, lighten(spec.top()));
                px(g, ox, oy, s, 16, 20, 2, 2, lighten(spec.top()));
            }
            case HOODIE -> {
                px(g, ox, oy, s, 7, 12, 10, 11, spec.top());
                px(g, ox, oy, s, 8, 14, 8, 2, lighten(spec.top()));
                px(g, ox, oy, s, 11, 15, 2, 6, darken(spec.top())); // zipper
                px(g, ox, oy, s, 9, 18, 6, 3, darken(spec.top())); // pouch
                px(g, ox, oy, s, 10, 19, 4, 1, lighten(spec.top()));
            }
            case OVERALLS -> {
                px(g, ox, oy, s, 7, 12, 10, 4, spec.accent());
                px(g, ox, oy, s, 7, 15, 10, 8, spec.top());
                px(g, ox, oy, s, 8, 12, 2, 4, spec.top());
                px(g, ox, oy, s, 14, 12, 2, 4, spec.top());
                px(g, ox, oy, s, 9, 12, 1, 1, FinverseTheme.ACCENT_GOLD); // button
                px(g, ox, oy, s, 14, 12, 1, 1, FinverseTheme.ACCENT_GOLD);
                px(g, ox, oy, s, 10, 18, 4, 3, darken(spec.top()));
                px(g, ox, oy, s, 11, 19, 2, 1, lighten(spec.top()));
            }
            case JACKET -> {
                px(g, ox, oy, s, 8, 13, 8, 9, lighten(spec.top()));
                px(g, ox, oy, s, 6, 12, 4, 11, spec.top());
                px(g, ox, oy, s, 14, 12, 4, 11, spec.top());
                px(g, ox, oy, s, 8, 12, 8, 2, darken(spec.top())); // collar
                px(g, ox, oy, s, 9, 16, 1, 1, FinverseTheme.ACCENT_GOLD); // snap
                px(g, ox, oy, s, 14, 16, 1, 1, FinverseTheme.ACCENT_GOLD);
            }
            default -> {
                px(g, ox, oy, s, 7, 12, 10, 11, spec.top());
                px(g, ox, oy, s, 8, 13, 8, 3, lighten(spec.top()));
                px(g, ox, oy, s, 9, 17, 6, 1, darken(spec.top()));
                px(g, ox, oy, s, 11, 12, 2, 2, lighten(spec.skin())); // neck
            }
        }
        if (spec.secondary() == Secondary.STAR) {
            PixelStarBadge.paint(g, ox + 11 * s, oy + 17 * s, Math.max(2, s), spec.accent());
        }
        if (spec.secondary() == Secondary.WATCH) {
            px(g, ox, oy, s, 5, 18, 3, 2, FinverseTheme.ACCENT_GOLD_DARK);
            px(g, ox, oy, s, 6, 18, 1, 1, FinverseTheme.ACCENT_GOLD);
        }
        if (spec.secondary() == Secondary.FRECKLES) {
            // also on arms later — chest freckles peek
            px(g, ox, oy, s, 9, 14, 1, 1, darken(spec.skin()));
        }
    }

    private static void paintArmsAndHands(Graphics2D g, int ox, int oy, int s, Spec spec, int phase,
                                          Gesture gesture) {
        if (gesture == Gesture.CELEBRATE || gesture == Gesture.CHEER) {
            // both arms up
            px(g, ox, oy, s, 3, 8, 3, 5, spec.top());
            px(g, ox, oy, s, 18, 8, 3, 5, spec.top());
            px(g, ox, oy, s, 2, 5, 3, 4, spec.skin());
            px(g, ox, oy, s, 19, 5, 3, 4, spec.skin());
            return;
        }
        if (gesture == Gesture.SHAKE) {
            // hands to cheeks / defensive
            px(g, ox, oy, s, 5, 10, 3, 4, spec.top());
            px(g, ox, oy, s, 16, 10, 3, 4, spec.top());
            px(g, ox, oy, s, 6, 8, 3, 3, spec.skin());
            px(g, ox, oy, s, 15, 8, 3, 3, spec.skin());
            return;
        }
        if (gesture == Gesture.POINT) {
            // left arm down, right arm points toward lesson text (screen-left of host)
            px(g, ox, oy, s, 4, 13, 3, 5, spec.top());
            px(g, ox, oy, s, 17, 10, 3, 4, spec.top());
            px(g, ox, oy, s, 3, 17, 3, 4, spec.skin());
            px(g, ox, oy, s, 15, 8, 4, 3, spec.skin()); // point across
            px(g, ox, oy, s, 14, 7, 2, 2, darken(spec.skin()));
            return;
        }
        // upper arms
        px(g, ox, oy, s, 4, 13, 3, 5, spec.top());
        px(g, ox, oy, s, 17, 13, 3, 5, spec.top());
        // forearms / hands
        int wave = (spec.expr() == Expression.SMILE || spec.expr() == Expression.BLUSH)
                ? ((phase / 8) % 2) : 0;
        if (gesture == Gesture.NOD) {
            wave = 0;
        }
        px(g, ox, oy, s, 3, 17, 3, 4, spec.skin());
        px(g, ox, oy, s, 18, 17 - wave, 3, 4, spec.skin());
        px(g, ox, oy, s, 3, 20, 3, 2, darken(spec.skin()));
        px(g, ox, oy, s, 18, 20 - wave, 3, 2, darken(spec.skin()));
        // fingers
        px(g, ox, oy, s, 3, 21, 1, 1, darken(spec.skin()));
        px(g, ox, oy, s, 5, 21, 1, 1, darken(spec.skin()));
        px(g, ox, oy, s, 18, 21 - wave, 1, 1, darken(spec.skin()));
        px(g, ox, oy, s, 20, 21 - wave, 1, 1, darken(spec.skin()));
    }

    private static void paintBackpack(Graphics2D g, int ox, int oy, int s, Color accent) {
        px(g, ox, oy, s, 18, 14, 5, 8, accent);
        px(g, ox, oy, s, 19, 15, 3, 5, lighten(accent));
        px(g, ox, oy, s, 20, 16, 1, 2, FinverseTheme.ACCENT_GOLD);
    }

    private static void paintHead(Graphics2D g, int ox, int oy, int s, Spec spec, boolean blink, int phase) {
        // head fill (rounded-ish via layered rects)
        px(g, ox, oy, s, 8, 3, 8, 9, spec.skin());
        px(g, ox, oy, s, 7, 4, 10, 7, spec.skin());
        px(g, ox, oy, s, 9, 2, 6, 1, spec.skin());
        // ear
        px(g, ox, oy, s, 6, 7, 2, 3, spec.skin());
        px(g, ox, oy, s, 16, 7, 2, 3, spec.skin());
        px(g, ox, oy, s, 6, 8, 1, 1, darken(spec.skin()));
        px(g, ox, oy, s, 17, 8, 1, 1, darken(spec.skin()));

        paintHair(g, ox, oy, s, spec);

        if (spec.faceAway()) {
            px(g, ox, oy, s, 8, 4, 8, 7, spec.hair());
            px(g, ox, oy, s, 9, 5, 6, 4, darken(spec.hair()));
            paintPrimary(g, ox, oy, s, spec);
            return;
        }

        paintFace(g, ox, oy, s, spec, blink);
        if (spec.secondary() == Secondary.FRECKLES) {
            px(g, ox, oy, s, 8, 9, 1, 1, darken(spec.skin()));
            px(g, ox, oy, s, 10, 10, 1, 1, darken(spec.skin()));
            px(g, ox, oy, s, 14, 9, 1, 1, darken(spec.skin()));
            px(g, ox, oy, s, 15, 10, 1, 1, darken(spec.skin()));
        }
        if (spec.secondary() == Secondary.EARRINGS) {
            px(g, ox, oy, s, 6, 9, 1, 2, FinverseTheme.ACCENT_GOLD);
            px(g, ox, oy, s, 17, 9, 1, 2, FinverseTheme.ACCENT_GOLD);
        }
        paintPrimary(g, ox, oy, s, spec);
    }

    private static void paintHair(Graphics2D g, int ox, int oy, int s, Spec spec) {
        Color h = spec.hair();
        switch (spec.primary()) {
            case HOOD -> {
                px(g, ox, oy, s, 6, 1, 12, 5, h);
                px(g, ox, oy, s, 5, 4, 3, 5, h);
                px(g, ox, oy, s, 16, 4, 3, 5, h);
                px(g, ox, oy, s, 7, 2, 10, 2, lighten(h));
                px(g, ox, oy, s, 9, 5, 6, 1, darken(h)); // hood opening
            }
            case BEANIE -> {
                px(g, ox, oy, s, 7, 1, 10, 4, h);
                px(g, ox, oy, s, 8, 0, 8, 2, lighten(h));
                px(g, ox, oy, s, 6, 3, 3, 4, h);
                px(g, ox, oy, s, 15, 3, 3, 4, h);
                px(g, ox, oy, s, 7, 4, 2, 1, FinverseTheme.ACCENT_GOLD); // pom tip
            }
            case CAP -> {
                px(g, ox, oy, s, 7, 1, 10, 3, h);
                px(g, ox, oy, s, 5, 3, 5, 2, h); // brim
                px(g, ox, oy, s, 8, 4, 8, 2, darken(spec.skin())); // fringe
                px(g, ox, oy, s, 9, 2, 2, 1, lighten(h)); // button
            }
            case CROWN -> {
                px(g, ox, oy, s, 8, 0, 8, 3, FinverseTheme.ACCENT_GOLD);
                px(g, ox, oy, s, 8, 0, 1, 2, FinverseTheme.ACCENT_GOLD_DARK);
                px(g, ox, oy, s, 11, 0, 1, 2, FinverseTheme.ACCENT_GOLD_DARK);
                px(g, ox, oy, s, 14, 0, 1, 2, FinverseTheme.ACCENT_GOLD_DARK);
                px(g, ox, oy, s, 8, 3, 8, 2, h);
            }
            case FLOWER -> {
                px(g, ox, oy, s, 8, 1, 8, 3, h);
                px(g, ox, oy, s, 15, 1, 4, 4, h);
                px(g, ox, oy, s, 16, 0, 2, 2, FinverseTheme.CHROME_PRIMARY);
                px(g, ox, oy, s, 17, 1, 1, 1, FinverseTheme.ACCENT_GOLD);
            }
            case EARMUFFS -> {
                px(g, ox, oy, s, 8, 1, 8, 3, h);
                px(g, ox, oy, s, 7, 2, 1, 2, h);
                px(g, ox, oy, s, 16, 2, 1, 2, h);
            }
            default -> {
                // unique bangs per unit id
                px(g, ox, oy, s, 8, 1, 8, 3, h);
                px(g, ox, oy, s, 7, 2, 2, 3, h);
                px(g, ox, oy, s, 15, 2, 2, 3, h);
                if (spec.unitId() == 6) { // fluffy red
                    px(g, ox, oy, s, 6, 1, 3, 4, h);
                    px(g, ox, oy, s, 15, 1, 3, 4, h);
                    px(g, ox, oy, s, 9, 0, 6, 2, lighten(h));
                }
                if (spec.unitId() == 9) { // pigtails
                    px(g, ox, oy, s, 5, 4, 3, 4, h);
                    px(g, ox, oy, s, 16, 4, 3, 4, h);
                    px(g, ox, oy, s, 5, 7, 2, 2, h);
                    px(g, ox, oy, s, 17, 7, 2, 2, h);
                }
                if (spec.unitId() == 7) {
                    px(g, ox, oy, s, 8, 1, 8, 2, h); // bob
                }
            }
        }
    }

    private static void paintFace(Graphics2D g, int ox, int oy, int s, Spec spec, boolean blink) {
        // blush always soft for teachers
        if (spec.expr() != Expression.SLEEPY) {
            px(g, ox, oy, s, 7, 9, 2, 1, FinverseTheme.CHROME_PRIMARY);
            px(g, ox, oy, s, 15, 9, 2, 1, FinverseTheme.CHROME_PRIMARY);
        }
        if (blink && spec.expr() != Expression.SLEEPY) {
            px(g, ox, oy, s, 9, 6, 2, 1, OUT);
            px(g, ox, oy, s, 13, 6, 2, 1, OUT);
            paintMouth(g, ox, oy, s, spec);
            return;
        }
        switch (spec.expr()) {
            case WINK -> {
                // open left eye with white + pupil
                px(g, ox, oy, s, 9, 5, 2, 2, EYE_W);
                px(g, ox, oy, s, 9, 5, 2, 2, OUT);
                px(g, ox, oy, s, 9, 5, 1, 1, EYE_W);
                px(g, ox, oy, s, 10, 6, 1, 1, OUT);
                px(g, ox, oy, s, 13, 6, 2, 1, OUT); // wink line
                px(g, ox, oy, s, 8, 5, 1, 1, OUT); // brow
            }
            case GASP -> {
                eyeOpen(g, ox, oy, s, 9, 5);
                eyeOpen(g, ox, oy, s, 13, 5);
                px(g, ox, oy, s, 9, 4, 2, 1, OUT);
                px(g, ox, oy, s, 13, 4, 2, 1, OUT);
                px(g, ox, oy, s, 11, 9, 2, 2, OUT);
                px(g, ox, oy, s, 11, 9, 2, 1, spec.skin()); // O hollow
            }
            case SLEEPY -> {
                px(g, ox, oy, s, 9, 6, 2, 1, OUT);
                px(g, ox, oy, s, 13, 6, 2, 1, OUT);
                px(g, ox, oy, s, 11, 9, 2, 1, OUT);
                // zzz
                px(g, ox, oy, s, 17, 3, 1, 1, FinverseTheme.CHROME_ACCENT);
                px(g, ox, oy, s, 18, 2, 1, 1, FinverseTheme.CHROME_ACCENT);
            }
            case DETERMINED -> {
                px(g, ox, oy, s, 9, 4, 2, 1, OUT);
                px(g, ox, oy, s, 13, 4, 2, 1, OUT);
                eyeOpen(g, ox, oy, s, 9, 5);
                eyeOpen(g, ox, oy, s, 13, 5);
                px(g, ox, oy, s, 11, 9, 2, 1, OUT);
            }
            case BLUSH -> {
                eyeOpen(g, ox, oy, s, 9, 5);
                eyeOpen(g, ox, oy, s, 13, 5);
                px(g, ox, oy, s, 7, 8, 3, 2, FinverseTheme.CHROME_PRIMARY);
                px(g, ox, oy, s, 14, 8, 3, 2, FinverseTheme.CHROME_PRIMARY);
                px(g, ox, oy, s, 11, 9, 2, 1, OUT);
            }
            default -> { // SMILE — Finn-like big eyes
                eyeOpen(g, ox, oy, s, 9, 5);
                eyeOpen(g, ox, oy, s, 13, 5);
                paintMouth(g, ox, oy, s, spec);
            }
        }
        if (spec.expr() != Expression.GASP && spec.expr() != Expression.SLEEPY
                && spec.expr() != Expression.SMILE) {
            paintMouth(g, ox, oy, s, spec);
        }
    }

    private static void eyeOpen(Graphics2D g, int ox, int oy, int s, int gx, int gy) {
        px(g, ox, oy, s, gx, gy, 2, 2, OUT);
        px(g, ox, oy, s, gx, gy, 2, 1, EYE_W);
        px(g, ox, oy, s, gx, gy + 1, 1, 1, EYE_W);
        px(g, ox, oy, s, gx + 1, gy + 1, 1, 1, OUT); // pupil
    }

    private static void paintMouth(Graphics2D g, int ox, int oy, int s, Spec spec) {
        switch (spec.expr()) {
            case DETERMINED -> px(g, ox, oy, s, 11, 9, 2, 1, OUT);
            case GASP -> { /* drawn in face */ }
            case SLEEPY -> px(g, ox, oy, s, 11, 9, 2, 1, OUT);
            case WINK, SMILE, BLUSH -> {
                px(g, ox, oy, s, 10, 9, 1, 1, OUT);
                px(g, ox, oy, s, 11, 10, 2, 1, OUT);
                px(g, ox, oy, s, 13, 9, 1, 1, OUT);
            }
            default -> px(g, ox, oy, s, 11, 9, 2, 1, OUT);
        }
    }

    private static void paintPrimary(Graphics2D g, int ox, int oy, int s, Spec spec) {
        Color a = spec.accent();
        switch (spec.primary()) {
            case GLASSES -> {
                px(g, ox, oy, s, 8, 5, 3, 3, a);
                px(g, ox, oy, s, 13, 5, 3, 3, a);
                px(g, ox, oy, s, 9, 6, 1, 1, EYE_W);
                px(g, ox, oy, s, 14, 6, 1, 1, EYE_W);
                px(g, ox, oy, s, 11, 6, 2, 1, a);
            }
            case HEADPHONES -> {
                px(g, ox, oy, s, 5, 4, 3, 5, a);
                px(g, ox, oy, s, 16, 4, 3, 5, a);
                px(g, ox, oy, s, 7, 3, 10, 2, a);
                px(g, ox, oy, s, 6, 5, 1, 2, lighten(a));
                px(g, ox, oy, s, 17, 5, 1, 2, lighten(a));
                // mic boom
                px(g, ox, oy, s, 5, 8, 2, 1, darken(a));
                px(g, ox, oy, s, 4, 9, 2, 1, darken(a));
            }
            case EARMUFFS -> {
                px(g, ox, oy, s, 5, 5, 3, 4, a);
                px(g, ox, oy, s, 16, 5, 3, 4, a);
                px(g, ox, oy, s, 7, 4, 10, 2, a);
                px(g, ox, oy, s, 6, 6, 1, 2, lighten(a));
            }
            case SCARF -> {
                px(g, ox, oy, s, 7, 11, 10, 3, a);
                px(g, ox, oy, s, 14, 13, 3, 5, a);
                px(g, ox, oy, s, 15, 14, 1, 2, lighten(a));
                px(g, ox, oy, s, 8, 12, 2, 1, FinverseTheme.ACCENT_GAIN);
                px(g, ox, oy, s, 12, 12, 2, 1, FinverseTheme.ACCENT_LOSS);
            }
            case BANDANA -> {
                px(g, ox, oy, s, 7, 2, 10, 3, a);
                px(g, ox, oy, s, 15, 4, 3, 3, a);
            }
            case VISOR -> {
                px(g, ox, oy, s, 7, 4, 10, 4, a);
                px(g, ox, oy, s, 8, 5, 8, 2, darken(a));
                px(g, ox, oy, s, 9, 6, 2, 1, FinverseTheme.ACCENT_GOLD);
            }
            default -> { }
        }
    }

    /** Held teaching prop unique to the unit. */
    private static void paintTeacherProp(Graphics2D g, int ox, int oy, int s, Spec spec, int phase) {
        int bob = (phase / 6) % 2;
        int id = spec.unitId();
        switch (id) {
            case 1 -> { // coin jar
                px(g, ox, oy, s, 1, 19 + bob, 4, 1, FinverseTheme.ACCENT_GOLD_DARK);
                px(g, ox, oy, s, 0, 20 + bob, 6, 5, OUT);
                px(g, ox, oy, s, 1, 21 + bob, 4, 3, FinverseTheme.ACCENT_GAIN);
                px(g, ox, oy, s, 2, 22 + bob, 2, 1, FinverseTheme.ACCENT_GOLD);
            }
            case 2 -> { // share pizza slice
                px(g, ox, oy, s, 19, 18 + bob, 4, 5, FinverseTheme.ACCENT_GOLD);
                px(g, ox, oy, s, 20, 19 + bob, 2, 3, FinverseTheme.CHROME_PRIMARY);
            }
            case 3 -> { // tiny bell / market
                px(g, ox, oy, s, 19, 17 + bob, 3, 3, FinverseTheme.ACCENT_GOLD);
                px(g, ox, oy, s, 20, 20 + bob, 1, 2, OUT);
            }
            case 4 -> { // share slip
                px(g, ox, oy, s, 19, 18 + bob, 4, 5, FinverseTheme.BG_PANEL);
                px(g, ox, oy, s, 19, 18 + bob, 4, 5, OUT);
                px(g, ox, oy, s, 20, 19 + bob, 2, 1, FinverseTheme.BRAND_POP);
                px(g, ox, oy, s, 20, 21 + bob, 2, 1, FinverseTheme.TEXT_SECONDARY);
            }
            case 5 -> { // up/down arrows
                px(g, ox, oy, s, 1, 18 + bob, 2, 3, FinverseTheme.ACCENT_GAIN_DARK);
                px(g, ox, oy, s, 20, 18 + bob, 2, 3, FinverseTheme.ACCENT_LOSS_DARK);
            }
            case 6 -> { // three mini jars
                px(g, ox, oy, s, 0, 20 + bob, 2, 3, FinverseTheme.ACCENT_GAIN);
                px(g, ox, oy, s, 2, 20 + bob, 2, 3, FinverseTheme.CHROME_PRIMARY);
                px(g, ox, oy, s, 4, 20 + bob, 2, 3, FinverseTheme.ACCENT_GOLD);
            }
            case 7 -> { // chart clipboard
                px(g, ox, oy, s, 19, 16 + bob, 5, 7, FinverseTheme.BG_PANEL);
                px(g, ox, oy, s, 19, 16 + bob, 5, 7, OUT);
                px(g, ox, oy, s, 20, 20 + bob, 1, 1, FinverseTheme.ACCENT_GAIN_DARK);
                px(g, ox, oy, s, 21, 19 + bob, 1, 1, FinverseTheme.ACCENT_GAIN_DARK);
                px(g, ox, oy, s, 22, 18 + bob, 1, 1, FinverseTheme.ACCENT_GAIN_DARK);
            }
            case 8 -> { // lantern
                px(g, ox, oy, s, 1, 17 + bob, 3, 4, FinverseTheme.ACCENT_GOLD);
                px(g, ox, oy, s, 2, 18 + bob, 1, 2, FinverseTheme.ACCENT_GOLD_DARK);
                px(g, ox, oy, s, 2, 16 + bob, 1, 1, OUT);
            }
            case 9 -> { // clipboard plan
                px(g, ox, oy, s, 19, 16 + bob, 4, 6, FinverseTheme.BG_PANEL);
                px(g, ox, oy, s, 19, 16 + bob, 4, 6, OUT);
                px(g, ox, oy, s, 20, 18 + bob, 2, 1, FinverseTheme.TEXT_SECONDARY);
                px(g, ox, oy, s, 20, 20 + bob, 2, 1, FinverseTheme.ACCENT_LOSS);
            }
            case 10 -> { // notepad
                px(g, ox, oy, s, 1, 18 + bob, 4, 5, FinverseTheme.BG_PANEL);
                px(g, ox, oy, s, 1, 18 + bob, 4, 5, OUT);
                px(g, ox, oy, s, 2, 20 + bob, 2, 1, FinverseTheme.CHROME_ACCENT);
            }
            case 11 -> { // ticket
                px(g, ox, oy, s, 19, 19 + bob, 5, 3, FinverseTheme.ACCENT_GOLD);
                px(g, ox, oy, s, 20, 20 + bob, 3, 1, FinverseTheme.BRAND_POP);
            }
            case 12 -> { // scales
                px(g, ox, oy, s, 19, 17 + bob, 1, 5, OUT);
                px(g, ox, oy, s, 17, 19 + bob, 5, 1, FinverseTheme.ACCENT_GOLD);
                px(g, ox, oy, s, 17, 20 + bob, 2, 2, FinverseTheme.CHROME_ACCENT);
                px(g, ox, oy, s, 20, 20 + bob, 2, 2, FinverseTheme.CHROME_ACCENT);
            }
            default -> { }
        }
    }

    private static void px(Graphics2D g, int ox, int oy, int s,
                           int gx, int gy, int gw, int gh, Color c) {
        g.setColor(c);
        g.fillRect(ox + gx * s, oy + gy * s, gw * s, gh * s);
    }

    private static Color darken(Color c) {
        return new Color(Math.max(0, c.getRed() - 35), Math.max(0, c.getGreen() - 35),
                Math.max(0, c.getBlue() - 35));
    }

    private static Color lighten(Color c) {
        return new Color(Math.min(255, c.getRed() + 40), Math.min(255, c.getGreen() + 40),
                Math.min(255, c.getBlue() + 40));
    }
}
