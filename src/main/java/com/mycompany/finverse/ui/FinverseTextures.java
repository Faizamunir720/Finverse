package com.mycompany.finverse.ui;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Soft banded chrome + visible playground layers (coins, stars, vault bricks).
 * Header must read as a game masthead — not a flat pink strip.
 */
public final class FinverseTextures {
    private FinverseTextures() {}

    /** Soft banded fill — cardstock depth. */
    public static void paintGrain(Graphics2D g, int w, int h, Color base, int seed) {
        g.setColor(base);
        g.fillRect(0, 0, w, h);
        for (int y = 0; y < h; y += 10) {
            float t = ((y / 10 + seed) % 8) / 8f;
            g.setColor(mix(base, Color.WHITE, 0.03f + t * 0.07f));
            g.fillRect(0, y, w, 5);
            g.setColor(mix(base, Color.BLACK, 0.025f));
            g.fillRect(0, y + 5, w, 1);
        }
        g.setColor(mix(base, Color.WHITE, 0.05f));
        for (int y = 4; y < h; y += 16) {
            g.fillRect(0, y, w, 1);
        }
    }

    /** Nav sidebar: cool banded accent. */
    public static void paintNavChrome(Graphics2D g, int w, int h, int phase) {
        paintGrain(g, w, h, FinverseTheme.CHROME_ACCENT, 3);
        // tiny drifting coins down the rail
        for (int i = 0; i < 8; i++) {
            int y = (i * 90 + phase * 2) % Math.max(1, h + 20) - 10;
            int x = 10 + (i % 3) * 14;
            paintCoin(g, x, y, 5 + i % 3, 90);
        }
        g.setColor(mix(FinverseTheme.CHROME_PRIMARY, Color.WHITE, 0.25f));
        g.fillRect(0, 0, 3, h);
        g.setColor(mix(FinverseTheme.CHROME_ACCENT, Color.WHITE, 0.15f));
        g.fillRect(3, 0, 2, h);
        g.setColor(FinverseTheme.TEXT_PRIMARY);
        g.fillRect(w - 2, 0, 2, h);
        int washY = (phase / 2) % Math.max(1, h + 80) - 40;
        g.setColor(new Color(255, 255, 255, 28));
        g.fillRect(0, washY, w, 36);
    }

    /** Content canvas: bands + soft coin drift (playground, not sterile). */
    public static void paintCanvasGrain(Graphics2D g, int w, int h, int phase) {
        paintGrain(g, w, h, FinverseTheme.BG_CANVAS, 2);
        g.setColor(new Color(175, 190, 220, 22));
        for (int i = -h; i < w + h; i += 40) {
            int shift = (phase / 30) % 40;
            g.drawLine(i + shift, 0, i + shift + h, h);
        }
        for (int i = 0; i < 22; i++) {
            int x = (i * 73 + phase) % Math.max(1, w);
            int y = (i * 41 + phase / 2) % Math.max(1, h);
            paintCoin(g, x, y, 3 + (i % 3), 55);
        }
    }

    /**
     * FINVERSE masthead playground — vault bricks, floating coins, stars, jar, sheen.
     * Intentionally bold so it never reads as a plain pink rectangle.
     */
    public static void paintHeaderChrome(Graphics2D g, int w, int h, int phase) {
        // base pink chrome
        paintGrain(g, w, h, FinverseTheme.CHROME_PRIMARY, 19 + phase / 40);

        // vault brick / tile pattern (visible texture)
        int tile = 14;
        for (int y = 0; y < h; y += tile) {
            int rowOff = ((y / tile) % 2) * (tile / 2);
            for (int x = -tile + rowOff; x < w; x += tile) {
                boolean dark = ((x / tile) + (y / tile) + phase / 80) % 3 == 0;
                g.setColor(dark
                        ? new Color(255, 255, 255, 38)
                        : new Color(0, 0, 0, 16));
                g.fillRect(x, y, tile - 1, tile - 1);
            }
        }

        // warm top wash + bottom brand stripes
        g.setColor(mix(FinverseTheme.CHROME_PRIMARY, Color.WHITE, 0.18f));
        g.fillRect(0, 0, w, Math.max(10, h / 4));
        g.setColor(new Color(
                FinverseTheme.BRAND_POP.getRed(),
                FinverseTheme.BRAND_POP.getGreen(),
                FinverseTheme.BRAND_POP.getBlue(), 90));
        g.fillRect(0, h - 6, w, 6);
        g.setColor(new Color(
                FinverseTheme.ACCENT_GOLD.getRed(),
                FinverseTheme.ACCENT_GOLD.getGreen(),
                FinverseTheme.ACCENT_GOLD.getBlue(), 110));
        g.fillRect(0, h - 10, w, 4);

        // floating gold coins (large enough to notice)
        for (int i = 0; i < 18; i++) {
            int x = (i * 91 + phase * 3) % Math.max(1, w + 40) - 20;
            int bob = (int) (Math.sin((phase + i * 17) * 0.09) * 5);
            int y = 10 + (i * 19) % Math.max(1, h - 28) + bob;
            paintCoin(g, x, y, 7 + (i % 4), 160);
        }

        // pixel stars
        for (int i = 0; i < 10; i++) {
            int x = (i * 127 + phase) % Math.max(1, w);
            int y = 8 + (i * 29 + phase / 2) % Math.max(1, h - 16);
            paintStar(g, x, y, 2 + i % 2, 140);
        }

        // left vault jar prop
        paintMiniJar(g, 18, h / 2 - 18 + (phase / 12 % 2), phase);

        // drifting sheen
        int sheenX = (phase * 4) % Math.max(1, w + 160) - 80;
        g.setColor(new Color(255, 255, 255, 40));
        g.fillRect(sheenX, 0, 56, h);
        g.setColor(new Color(255, 255, 255, 18));
        g.fillRect(sheenX + 56, 0, 32, h);

        // left brand rail
        g.setColor(mix(FinverseTheme.ACCENT_GOLD, FinverseTheme.CHROME_PRIMARY, 0.25f));
        g.fillRect(0, 0, 8, h);
        g.setColor(FinverseTheme.TEXT_PRIMARY);
        g.fillRect(0, 0, 3, h);
        g.setColor(FinverseTheme.BRAND_POP);
        g.fillRect(3, 0, 2, h);
    }

    /** Lesson / wallet scene backdrop — denser coin particles + soft vignette corners. */
    public static void paintPlaygroundScene(Graphics2D g, int w, int h, int phase) {
        g.setColor(FinverseTheme.BG_PANEL);
        g.fillRoundRect(0, 0, w, h, 18, 18);
        // particle field
        for (int i = 0; i < 28; i++) {
            int x = (i * 53 + phase / 2) % Math.max(1, w - 6);
            int y = (i * 37 + phase / 3) % Math.max(1, h - 6);
            paintCoin(g, x, y, 3 + (i % 3), 70);
        }
        // corner vignette
        g.setColor(new Color(59, 51, 85, 18));
        g.fillRect(0, 0, w, 10);
        g.fillRect(0, h - 12, w, 12);
        g.fillRect(0, 0, 10, h);
        g.fillRect(w - 10, 0, 10, h);
        // outline
        g.setColor(FinverseTheme.TEXT_PRIMARY);
        g.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);
        g.drawRoundRect(2, 2, w - 5, h - 5, 16, 16);
    }

    public static void paintCoin(Graphics2D g, int x, int y, int size, int alpha) {
        alpha = Math.max(20, Math.min(220, alpha));
        Color gold = FinverseTheme.ACCENT_GOLD;
        g.setColor(new Color(gold.getRed(), gold.getGreen(), gold.getBlue(), alpha));
        g.fillOval(x, y, size, size);
        g.setColor(new Color(
                FinverseTheme.ACCENT_GOLD_DARK.getRed(),
                FinverseTheme.ACCENT_GOLD_DARK.getGreen(),
                FinverseTheme.ACCENT_GOLD_DARK.getBlue(), Math.min(200, alpha + 20)));
        g.drawOval(x, y, size, size);
        if (size >= 6) {
            g.setColor(new Color(255, 255, 255, Math.min(180, alpha)));
            g.fillRect(x + size / 3, y + size / 4, Math.max(1, size / 4), Math.max(1, size / 5));
        }
    }

    public static void paintStar(Graphics2D g, int x, int y, int arm, int alpha) {
        g.setColor(new Color(255, 255, 255, alpha));
        g.fillRect(x - arm, y, arm * 2 + 1, 1);
        g.fillRect(x, y - arm, 1, arm * 2 + 1);
        g.setColor(new Color(
                FinverseTheme.ACCENT_GOLD.getRed(),
                FinverseTheme.ACCENT_GOLD.getGreen(),
                FinverseTheme.ACCENT_GOLD.getBlue(), alpha));
        g.fillRect(x, y, 1, 1);
    }

    public static void paintMiniJar(Graphics2D g, int x, int y, int phase) {
        g.setColor(FinverseTheme.TEXT_PRIMARY);
        g.fillRect(x + 4, y + 8, 28, 30);
        g.setColor(new Color(175, 230, 210));
        g.fillRect(x + 6, y + 10, 24, 26);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillOval(x + 10, y + 18 + (phase / 10 % 2), 6, 6);
        g.fillOval(x + 20, y + 24, 6, 6);
        g.setColor(FinverseTheme.CHROME_PRIMARY);
        g.fillRect(x + 2, y + 4, 32, 8);
        g.setColor(FinverseTheme.BRAND_POP);
        g.fillRect(x + 2, y + 4, 32, 3);
        g.setColor(FinverseTheme.ACCENT_GOLD);
        g.fillOval(x + 14, y, 8, 8);
    }

    public static Color mix(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (a.getRed() + (b.getRed() - a.getRed()) * t);
        int gr = (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, gr, bl);
    }
}
