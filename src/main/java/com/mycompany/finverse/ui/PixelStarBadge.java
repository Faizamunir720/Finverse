package com.mycompany.finverse.ui;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Shared star/badge glyph — same shape on trail buddies and sticker rewards
 * so character sheet + reward system share one visual vocabulary.
 */
public final class PixelStarBadge {
    private PixelStarBadge() {}

    /** Paint a chunky 5-point-ish pixel star centered at (cx, cy). */
    public static void paint(Graphics2D g, int cx, int cy, int scale, Color fill) {
        int s = Math.max(2, scale);
        Color edge = FinverseTheme.TEXT_PRIMARY;
        // simple plus+diamond star that reads at small sizes
        g.setColor(edge);
        g.fillRect(cx - s, cy - 2 * s, 2 * s, 4 * s);
        g.fillRect(cx - 2 * s, cy - s, 4 * s, 2 * s);
        g.setColor(fill);
        g.fillRect(cx - s + 1, cy - 2 * s + 1, 2 * s - 2, 4 * s - 2);
        g.fillRect(cx - 2 * s + 1, cy - s + 1, 4 * s - 2, 2 * s - 2);
        // sparkle core
        g.setColor(Color.WHITE);
        g.fillRect(cx - s / 2, cy - s / 2, Math.max(1, s), Math.max(1, s));
    }
}
