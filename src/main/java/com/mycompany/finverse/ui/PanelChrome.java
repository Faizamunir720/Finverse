package com.mycompany.finverse.ui;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Content wrapper with playground scene chrome (coins + vignette) instead of a blank card.
 */
public class PanelChrome extends JPanel {
    private int phase;

    public PanelChrome(JComponent content) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(6, 6, 8, 8));
        JPanel inner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                FinverseTextures.paintPlaygroundScene(g2, getWidth(), getHeight(), phase);
                g2.dispose();
                // don't call super with opaque fill — scene is the background
            }
        };
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(12, 14, 12, 14));
        if (content != null) {
            content.setOpaque(false);
            inner.add(content, BorderLayout.CENTER);
        }
        add(inner, BorderLayout.CENTER);
        Timer t = new Timer(60, e -> {
            phase++;
            inner.repaint();
        });
        t.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        // drop shadow plate
        g.setColor(FinverseTheme.CHROME_PRIMARY_DARK);
        g.fillRect(4, 4, getWidth() - 4, getHeight() - 4);
    }
}
