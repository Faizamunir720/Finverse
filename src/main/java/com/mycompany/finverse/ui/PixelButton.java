package com.mycompany.finverse.ui;

import com.mycompany.finverse.audio.SoundManager;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public class PixelButton extends JButton {
    public PixelButton(String text, Color background) {
        super(text);
        setBackground(background);
        setForeground(FinverseTheme.TEXT_PRIMARY);
        setFont(FinverseTheme.vt(20));
        setFocusPainted(false);
        setBorder(new PixelBevelBorder());
        setOpaque(true);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                setBorder(new PixelBevelBorder(true));
                if (isEnabled()) {
                    SoundManager.get().play(SoundManager.UI_CLICK);
                }
            }
            @Override public void mouseReleased(MouseEvent e) { setBorder(new PixelBevelBorder(false)); }
        });
    }
    @Override protected void paintComponent(Graphics g) {
        ((Graphics2D) g).setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_OFF); super.paintComponent(g);
    }
    public static PixelButton gainButton(String text) { return new PixelButton(text, FinverseTheme.ACCENT_GAIN); }
    public static PixelButton lossButton(String text) { return new PixelButton(text, FinverseTheme.ACCENT_LOSS); }
    public static PixelButton primaryButton(String text) { return new PixelButton(text, FinverseTheme.CHROME_PRIMARY); }
    public static PixelButton goldButton(String text) { return new PixelButton(text, FinverseTheme.ACCENT_GOLD_DARK); }
}
