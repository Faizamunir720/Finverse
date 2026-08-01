package com.mycompany.finverse.ui;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Finverse Coin Meadow world — trading / banking / learning motifs only,
 * Finverse pastels, layered motion for the full scroll height.
 */
public final class PixelVaultScene {
    private static final Color OUT = FinverseTheme.TEXT_PRIMARY;
    private static final Color SKY_TOP = Color.decode("#C5D9F5");
    private static final Color SKY_MID = FinverseTheme.BG_CANVAS;
    private static final Color HILL_FAR = Color.decode("#C8E0D4");
    private static final Color HILL_NEAR = Color.decode("#B5D6C8");
    private static final Color MEADOW = Color.decode("#D8EBD8");

    private PixelVaultScene() {}

    public static void paintWorldBase(Graphics2D g, int w, int h, int phase) {
        for (int y = 0; y < h; y += 4) {
            Color c = y < 120
                    ? lerp(SKY_TOP, SKY_MID, y / 120f)
                    : lerp(MEADOW, Color.decode("#E4F0E6"), (float) ((y - 120) % 200) / 200f);
            g.setColor(c);
            g.fillRect(0, y, w, 4);
        }

        for (int base = 60; base < h; base += 200) {
            paintHillRow(g, w, base + (phase / 40) % 3, 18, HILL_FAR);
        }
        for (int base = 100; base < h; base += 200) {
            paintHillRow(g, w, base, 28, HILL_NEAR);
        }

        // denser twinkles
        for (int i = 0; i < 40; i++) {
            int x = (i * 73 + phase / 2) % Math.max(1, w);
            int y = (i * 97 + phase / 5) % Math.max(1, h);
            if (((phase / 5 + i) % 6) == 0) continue;
            g.setColor(i % 3 == 0 ? FinverseTheme.ACCENT_GOLD : Color.WHITE);
            g.fillRect(x, y, 2, 2);
            if (i % 3 == 0) {
                g.fillRect(x - 2, y + 1, 6, 1);
                g.fillRect(x + 1, y - 2, 1, 6);
            }
        }

        // multi-speed clouds
        int d1 = (phase / 6) % (w + 140);
        int d2 = (phase / 10) % (w + 140);
        paintCloud(g, d1 - 90, 22, 3);
        paintCloud(g, (d2 + w / 3) % (w + 120) - 50, 44, 4);
        paintCloud(g, (d1 / 2 + w / 2) % (w + 100) - 40, 14, 3);
        paintCloud(g, w - ((phase / 7) % (w + 80)), 70, 3);
    }

    /**
     * Banking / trading / learn atmosphere tiled down the scroll —
     * jars, charts, coins, ticker, share notes, vault locks, study stars.
     */
    public static void paintFinanceAtmosphere(Graphics2D g, int w, int h, int phase) {
        // scrolling market ticker ribbons (learning the “wire”)
        for (int band = 90; band < h; band += 220) {
            paintTickerRibbon(g, w, band + (phase / 20) % 4, phase);
        }

        // floating practice coins
        for (int i = 0; i < 16; i++) {
            int baseX = (i * 89) % Math.max(1, w - 20);
            int baseY = 40 + (i * 113) % Math.max(1, h - 60);
            int fx = baseX + (int) (Math.sin(phase * 0.07 + i) * 10);
            int fy = baseY + (int) (Math.cos(phase * 0.09 + i * 0.5) * 6);
            paintCoin(g, fx, fy, 2 + (i % 2), phase + i * 3);
        }

        // vault jars along sides (banking)
        for (int y = 140; y < h; y += 180) {
            int bob = (int) (Math.sin(phase * 0.1 + y) * 3);
            paintCoinJar(g, 10, y + bob, 3, phase);
            paintCoinJar(g, w - 46, y + 40 - bob, 3, phase + 10);
        }

        // mini P&amp;L charts (trading)
        for (int y = 160; y < h; y += 240) {
            paintMiniChart(g, 8, y, 3, phase, true);
            paintMiniChart(g, w - 56, y + 70, 3, phase + 20, false);
        }

        // share certificates / paper notes drifting (ownership lesson)
        for (int i = 0; i < 5; i++) {
            int x = ((phase / 3) + i * 140) % (w + 40) - 20;
            int y = 120 + i * 200 + (int) (Math.sin(phase * 0.05 + i) * 8);
            if (y < h) paintShareNote(g, x, y, 2, phase + i);
        }

        // vault lock badges (security / stop-loss vibe)
        for (int y = 200; y < h; y += 280) {
            int pulse = (phase / 8 + y) % 6;
            paintVaultLock(g, w / 2 - 80 + (y % 40), y, 2, pulse);
        }

        // learning stars / sticker sparkles rising
        for (int i = 0; i < 10; i++) {
            int x = 30 + (i * 67) % Math.max(1, w - 60);
            int y = h - ((phase * 2 + i * 40) % (h + 40));
            paintLearnStar(g, x, y, 2);
        }

        // up/down arrows floating (price weather)
        for (int i = 0; i < 6; i++) {
            boolean up = i % 2 == 0;
            int x = 40 + i * (w / 7);
            int y = 80 + (i * 150) % Math.max(1, h - 100);
            int bob = (int) (Math.sin(phase * 0.12 + i) * 5);
            paintPriceArrow(g, x, y + bob, 2, up);
        }
    }

    public static void paintTickerRibbon(Graphics2D g, int w, int y, int phase) {
        g.setColor(new Color(59, 51, 85, 40));
        g.fillRect(0, y, w, 10);
        g.setColor(FinverseTheme.WIRE_BG);
        g.fillRect(0, y + 1, w, 8);
        String[] bits = {"FINN", "BUY", "HOLD", "VAULT", "XP", "PAPER", "+5", "ASK"};
        int scroll = phase * 2;
        g.setColor(FinverseTheme.ACCENT_GOLD);
        for (int i = 0; i < 12; i++) {
            int x = ((i * 70) - scroll) % (w + 70);
            if (x < -60) x += w + 70;
            String bit = bits[i % bits.length];
            // pixel “text” blocks (readable as ticker dashes)
            g.fillRect(x, y + 3, 3, 3);
            g.setColor(i % 2 == 0 ? FinverseTheme.ACCENT_GAIN : FinverseTheme.CHROME_PRIMARY);
            g.fillRect(x + 5, y + 3, bit.length() * 4, 3);
            g.setColor(FinverseTheme.ACCENT_GOLD);
        }
    }

    public static void paintCoin(Graphics2D g, int x, int y, int s, int phase) {
        int spin = (phase / 4) % 2;
        g.setColor(OUT);
        g.fillRect(x, y, (3 + spin) * s, 3 * s);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillRect(x + 1, y + 1, (3 + spin) * s - 2, 3 * s - 2);
        g.setColor(FinverseTheme.ACCENT_GOLD_DARK);
        g.fillRect(x + s, y + s, s, s);
    }

    public static void paintCoinJar(Graphics2D g, int x, int y, int s, int phase) {
        int shake = ((phase / 5) % 4 == 0) ? 1 : (((phase / 5) % 4 == 2) ? -1 : 0);
        int bob = (phase / 4) % 3;
        int lid = (phase / 10) % 5 == 0 ? 1 : 0;
        // shadow
        g.setColor(new Color(59, 51, 85, 50));
        g.fillRect(x + shake, y + 8 * s, 8 * s, s);
        // glass body (layered)
        g.setColor(OUT);
        g.fillRect(x + shake, y + 2 * s, 8 * s, 7 * s);
        g.setColor(new Color(175, 230, 210, 200));
        g.fillRect(x + 1 + shake, y + 2 * s + 1, 8 * s - 2, 7 * s - 2);
        g.setColor(new Color(210, 245, 235, 160));
        g.fillRect(x + 2 + shake, y + 3 * s, 2 * s, 5 * s); // left highlight
        // coins stacked inside with bob
        g.setColor(FinverseTheme.ACCENT_GOLD_DARK);
        g.fillRect(x + 2 * s + shake, y + 5 * s - bob, 4 * s, s);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillRect(x + 2 * s + 1 + shake, y + 4 * s - bob, 3 * s, s);
        g.fillRect(x + 3 * s + shake, y + 6 * s - bob / 2, 3 * s, s);
        g.setColor(Color.WHITE);
        g.fillRect(x + 3 * s + shake, y + 4 * s - bob, s, 1); // coin shine
        // rim / lid
        g.setColor(OUT);
        g.fillRect(x + s + shake, y + lid, 6 * s, 2 * s);
        g.setColor(FinverseTheme.CHROME_PRIMARY);
        g.fillRect(x + s + 1 + shake, y + 1 + lid, 6 * s - 2, 2 * s - 2);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillRect(x + 3 * s + shake, y - s + lid, 2 * s, s); // knob
        // sparkle
        if ((phase / 6 + x) % 4 == 0) {
            g.setColor(Color.WHITE);
            g.fillRect(x + 6 * s + shake, y + 3 * s, s, s);
        }
    }

    public static void paintMiniChart(Graphics2D g, int x, int y, int s, int phase, boolean rising) {
        g.setColor(OUT);
        g.fillRect(x, y, 14 * s, 10 * s);
        g.setColor(FinverseTheme.BG_PANEL);
        g.fillRect(x + 1, y + 1, 14 * s - 2, 10 * s - 2);
        g.setColor(FinverseTheme.CHROME_ACCENT);
        g.fillRect(x + 2, y + 2, 14 * s - 4, 2);
        // animated line
        Color line = rising ? FinverseTheme.ACCENT_GAIN_DARK : FinverseTheme.ACCENT_LOSS_DARK;
        g.setColor(line);
        int steps = 6;
        int progress = (phase / 4) % (steps + 2);
        for (int i = 0; i < Math.min(steps, progress); i++) {
            int px = x + 2 * s + i * 2 * s;
            int py = rising
                    ? y + 8 * s - i * s
                    : y + 3 * s + i * s;
            g.fillRect(px, py, 2 * s, s);
        }
    }

    public static void paintShareNote(Graphics2D g, int x, int y, int s, int phase) {
        int flutter = (int) (Math.sin(phase * 0.1) * 2);
        g.setColor(OUT);
        g.fillRect(x, y + flutter, 8 * s, 6 * s);
        g.setColor(FinverseTheme.BG_PANEL);
        g.fillRect(x + 1, y + flutter + 1, 8 * s - 2, 6 * s - 2);
        g.setColor(FinverseTheme.BRAND_POP);
        g.fillRect(x + 2 * s, y + flutter + 2 * s, 4 * s, s);
        g.setColor(FinverseTheme.TEXT_SECONDARY);
        g.fillRect(x + 2 * s, y + flutter + 4 * s, 5 * s, s);
        // star seal
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillRect(x + 6 * s, y + flutter + s, 2 * s, 2 * s);
    }

    public static void paintVaultLock(Graphics2D g, int x, int y, int s, int pulse) {
        g.setColor(OUT);
        g.fillRect(x, y + 2 * s, 6 * s, 5 * s);
        g.setColor(Color.decode("#9AA3B5"));
        g.fillRect(x + 1, y + 2 * s + 1, 6 * s - 2, 5 * s - 2);
        g.setColor(OUT);
        g.fillRect(x + 2 * s, y, 2 * s, 3 * s);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillRect(x + 2 * s + pulse / 3, y + 4 * s, 2 * s, 2 * s);
    }

    public static void paintLearnStar(Graphics2D g, int x, int y, int s) {
        if (y < -10) return;
        g.setColor(OUT);
        g.fillRect(x + s, y, s, 3 * s);
        g.fillRect(x, y + s, 3 * s, s);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillRect(x + s, y + 1, s, 3 * s - 2);
        g.fillRect(x + 1, y + s, 3 * s - 2, s);
        g.setColor(FinverseTheme.CHROME_PRIMARY);
        g.fillRect(x + s, y + s, s, s);
    }

    public static void paintPriceArrow(Graphics2D g, int x, int y, int s, boolean up) {
        Color c = up ? FinverseTheme.ACCENT_GAIN_DARK : FinverseTheme.ACCENT_LOSS_DARK;
        g.setColor(OUT);
        if (up) {
            g.fillRect(x + 2 * s, y, 2 * s, 5 * s);
            g.fillRect(x + s, y + s, 4 * s, s);
            g.fillRect(x, y + 2 * s, 6 * s, s);
        } else {
            g.fillRect(x + 2 * s, y, 2 * s, 5 * s);
            g.fillRect(x, y + 2 * s, 6 * s, s);
            g.fillRect(x + s, y + 3 * s, 4 * s, s);
        }
        g.setColor(c);
        if (up) {
            g.fillRect(x + 2 * s + 1, y + 1, 2 * s - 2, 5 * s - 2);
        } else {
            g.fillRect(x + 2 * s + 1, y + 1, 2 * s - 2, 5 * s - 2);
        }
    }

    private static void paintHillRow(Graphics2D g, int w, int y, int amp, Color c) {
        g.setColor(c);
        for (int x = 0; x < w; x += 40) {
            int bump = (int) (Math.sin(x * 0.04 + y * 0.01) * amp);
            g.fillRect(x, y + bump, 44, Math.max(20, amp * 2));
        }
    }

    public static void paintCloud(Graphics2D g, int x, int y, int s) {
        g.setColor(OUT);
        g.fillRect(x + s, y, 8 * s, 3 * s);
        g.fillRect(x, y + s, 11 * s, 3 * s);
        g.setColor(Color.WHITE);
        g.fillRect(x + s + 1, y + 1, 8 * s - 2, 3 * s - 2);
        g.fillRect(x + 1, y + s + 1, 11 * s - 2, 3 * s - 2);
        g.setColor(FinverseTheme.CHROME_ACCENT);
        g.fillRect(x + 2 * s, y + 2 * s, 4 * s, s);
    }

    public static void paintPathEdgeFlora(Graphics2D g, int pathX, int pathY, boolean left,
                                          int swayPx, int phase, int seed) {
        int s = 3;
        int ox = left ? pathX - 52 - (seed % 8) : pathX + 28 + (seed % 8);
        ox += swayPx;
        int oy = pathY - 8;

        g.setColor(FinverseTheme.ACCENT_GAIN_DARK);
        g.fillRect(ox + 2 * s, oy + 6 * s, s, 3 * s);
        g.fillRect(ox + 4 * s, oy + 5 * s, s, 4 * s);
        g.setColor(FinverseTheme.ACCENT_GAIN);
        g.fillRect(ox + s, oy + 7 * s, 5 * s, 2 * s);

        int kind = seed % 3;
        if (kind == 0) {
            paintCoinTree(g, ox - 4, oy - 18, 2, phase);
        } else if (kind == 1) {
            g.setColor(OUT);
            g.fillRect(ox + 3 * s, oy + 4 * s, s, 3 * s);
            g.setColor(FinverseTheme.CHROME_PRIMARY);
            g.fillRect(ox + 2 * s, oy + 2 * s, 3 * s, 3 * s);
            g.setColor(FinverseTheme.ACCENT_GOLD);
            g.fillRect(ox + 3 * s, oy + 3 * s, s, s);
        } else {
            // tiny jar at path edge
            paintCoinJar(g, ox, oy + 2 * s, 2, phase);
        }
    }

    public static void paintCoinTree(Graphics2D g, int x, int y, int s, int phase) {
        int sway = (int) (Math.sin(phase * 0.08) * s);
        g.setColor(OUT);
        g.fillRect(x + 3 * s, y + 6 * s, 2 * s, 7 * s);
        g.setColor(Color.decode("#A67C52"));
        g.fillRect(x + 3 * s + 1, y + 6 * s, 2 * s - 1, 7 * s);
        g.setColor(OUT);
        g.fillRect(x + sway, y + 2 * s, 8 * s, 4 * s);
        g.setColor(FinverseTheme.ACCENT_GAIN_DARK);
        g.fillRect(x + sway + 1, y + 2 * s + 1, 8 * s - 2, 4 * s - 2);
        g.setColor(FinverseTheme.ACCENT_GAIN);
        g.fillRect(x + 2 * s + sway, y + s, 4 * s, 3 * s);
        int bob = (phase / 5 + x) % 3;
        g.setColor(OUT);
        g.fillRect(x + s + sway, y + 5 * s - bob, 2 * s, 2 * s);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillRect(x + s + sway + 1, y + 5 * s - bob + 1, 2 * s - 2, 2 * s - 2);
    }

    public static void paintSoftGroundBand(Graphics2D g, int w, int y, int phase) {
        g.setColor(Color.decode("#C9DFC4"));
        g.fillRect(0, y, w, 10);
        g.setColor(FinverseTheme.CHROME_PRIMARY);
        for (int x = (phase / 3) % 12; x < w; x += 16) {
            g.fillRect(x, y + 2, 3, 3);
        }
        g.setColor(FinverseTheme.ACCENT_GOLD);
        for (int x = 8 + (phase / 4) % 10; x < w; x += 22) {
            g.fillRect(x, y + 5, 2, 2);
        }
        // tiny coin crumbs
        g.setColor(FinverseTheme.ACCENT_GOLD_DARK);
        for (int x = (phase / 2) % 30; x < w; x += 45) {
            g.fillRect(x, y + 7, 2, 2);
        }
    }

    private static Color lerp(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
}
