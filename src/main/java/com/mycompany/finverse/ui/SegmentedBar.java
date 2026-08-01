package com.mycompany.finverse.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JComponent;

public class SegmentedBar extends JComponent {
    private int value, maximum = 100;
    public SegmentedBar() { setPreferredSize(new Dimension(180, 12)); }
    public void setValue(int value) { this.value = Math.max(0, value); repaint(); }
    public void setMaximum(int maximum) { this.maximum = Math.max(1, maximum); repaint(); }
    @Override protected void paintComponent(Graphics g) {
        int blocks = Math.max(1, getWidth() / 9), filled = Math.min(blocks, (int) Math.ceil(blocks * value / (double) maximum));
        for (int i = 0; i < blocks; i++) { g.setColor(i < filled ? FinverseTheme.ACCENT_GOLD : FinverseTheme.BG_GRID_LINE); g.fillRect(i * 9, 0, 8, getHeight()); }
    }
}
