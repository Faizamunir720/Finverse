package com.mycompany.finverse.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;
import javax.swing.Timer;

/** Content host with textured canvas grain + soft ledger diagonals (not flat sterile blue). */
public class GridPanel extends JPanel {
    private int phase;

    public GridPanel() {
        setOpaque(true);
        setBackground(FinverseTheme.BG_CANVAS);
        Timer t = new Timer(80, e -> {
            phase++;
            repaint();
        });
        t.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        FinverseTextures.paintCanvasGrain(g2, getWidth(), getHeight(), phase);
        g2.setColor(new Color(FinverseTheme.BG_GRID_LINE.getRed(),
                FinverseTheme.BG_GRID_LINE.getGreen(),
                FinverseTheme.BG_GRID_LINE.getBlue(), 70));
        for (int x = 0; x < getWidth(); x += 12) {
            g2.drawLine(x, 0, x, getHeight());
        }
        for (int y = 0; y < getHeight(); y += 12) {
            g2.drawLine(0, y, getWidth(), y);
        }
    }
}
