package com.mycompany.finverse.ui;

import java.awt.Color;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/** Applies FlatLaf + fig-inspired Finverse colors. */
public final class UiTheme {
    private UiTheme() {}

    public static void install() {
        FinverseTheme.install();
    }

    public static JPanel headerBar(String title) {
        JPanel p = new JPanel();
        p.setBackground(FinverseTheme.CHROME_PRIMARY);
        p.setBorder(new EmptyBorder(14, 18, 14, 18));
        JLabel label = new JLabel(title);
        label.setForeground(FinverseTheme.TEXT_PRIMARY);
        label.setFont(FinverseTheme.pressStart(16));
        p.add(label);
        return p;
    }

    public static JButton primaryButton(String text) {
        JButton b = PixelButton.primaryButton(text);
        b.setMargin(new Insets(10, 20, 10, 20));
        return b;
    }

    public static JButton dangerButton(String text) {
        return PixelButton.lossButton(text);
    }

    public static JButton secondaryButton(String text) {
        return PixelButton.goldButton(text);
    }

    public static JButton navButton(String text, boolean selected) {
        JButton b = new PixelButton(text, selected ? FinverseTheme.BG_PANEL : FinverseTheme.CHROME_ACCENT);
        b.setHorizontalAlignment(JButton.LEFT);
        b.setFocusPainted(false);
        b.setFont(FinverseTheme.vt(18));
        b.setBackground(selected ? FinverseTheme.BG_PANEL : FinverseTheme.CHROME_ACCENT);
        b.setForeground(FinverseTheme.TEXT_PRIMARY);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, selected ? 4 : 0, 0, 0, FinverseTheme.BRAND_POP),
                new EmptyBorder(8, 14, 8, 12)));
        return b;
    }

    public static void pad(JComponent c) {
        c.setBorder(new EmptyBorder(28, 28, 28, 28));
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FinverseTheme.pressStart(14));
        l.setForeground(FinverseTheme.TEXT_PRIMARY);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FinverseTheme.vt(18));
        l.setForeground(FinverseTheme.TEXT_SECONDARY);
        return l;
    }
}
