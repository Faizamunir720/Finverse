package com.mycompany.finverse.ui;

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Insets;
import javax.swing.border.AbstractBorder;

public final class PixelBevelBorder extends AbstractBorder {
    private final boolean pressed;
    public PixelBevelBorder() { this(false); }
    public PixelBevelBorder(boolean pressed) { this.pressed = pressed; }
    @Override public Insets getBorderInsets(Component c) { return new Insets(2, 2, 2, 2); }
    @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        g.setColor(pressed ? FinverseTheme.CHROME_PRIMARY_DARK : FinverseTheme.CHROME_PRIMARY_LIGHT);
        g.fillRect(x, y, w, 2); g.fillRect(x, y, 2, h);
        g.setColor(pressed ? FinverseTheme.CHROME_PRIMARY_LIGHT : FinverseTheme.CHROME_PRIMARY_DARK);
        g.fillRect(x, y + h - 2, w, 2); g.fillRect(x + w - 2, y, 2, h);
    }
}
