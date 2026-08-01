package com.mycompany.finverse.ui;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import java.io.InputStream;
import javax.swing.ImageIcon;
import javax.swing.UIManager;

/**
 * Pastel Y2K Finverse palette — glossy plastic-cloud mood, not corporate olive.
 */
public final class FinverseTheme {
    public static final Color BG_CANVAS = Color.decode("#EAF0FB");
    public static final Color BG_PANEL = Color.decode("#FFFDF7");
    public static final Color BG_GRID_LINE = Color.decode("#D8E2F5");
    public static final Color CHROME_PRIMARY = Color.decode("#F7B8D0");
    public static final Color CHROME_PRIMARY_DARK = Color.decode("#E89BB8");
    public static final Color CHROME_PRIMARY_LIGHT = Color.decode("#FFD6E7");
    public static final Color CHROME_ACCENT = Color.decode("#AFCBEA");
    public static final Color BRAND_POP = Color.decode("#EE6FA0");
    public static final Color TEXT_PRIMARY = Color.decode("#3B3355");
    public static final Color TEXT_SECONDARY = Color.decode("#8A82A6");
    public static final Color ACCENT_GAIN = Color.decode("#8FE3C0");
    public static final Color ACCENT_GAIN_DARK = Color.decode("#5EBF9A");
    public static final Color ACCENT_LOSS = Color.decode("#F4978E");
    public static final Color ACCENT_LOSS_DARK = Color.decode("#D97870");
    public static final Color ACCENT_GOLD = Color.decode("#FCE18A");
    public static final Color ACCENT_GOLD_DARK = Color.decode("#E5C96A");
    public static final Color ACCENT_INFO = Color.decode("#AFCBEA");
    public static final Color WIRE_BG = Color.decode("#3B3355");
    public static final Color WIRE_FG = Color.decode("#FCE18A");

    private static final Font FALLBACK = new Font(Font.SANS_SERIF, Font.PLAIN, 16);
    private static final Font PRESS = font("fonts/PressStart2P-Regular.ttf", FALLBACK);
    private static final Font VT = font("fonts/VT323-Regular.ttf", FALLBACK);

    private FinverseTheme() {}

    private static Font font(String path, Font fallback) {
        try (InputStream in = FinverseTheme.class.getClassLoader().getResourceAsStream(path)) {
            return in == null ? fallback : Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception ignored) {
            return fallback;
        }
    }

    public static Font pressStart(float size) {
        return PRESS.deriveFont(size);
    }

    public static Font vt(float size) {
        return VT.deriveFont(size);
    }

    public static ImageIcon loadIcon(String name) {
        return loadIcon(name, 20);
    }

    public static ImageIcon loadIcon(String name, int px) {
        java.net.URL url = FinverseTheme.class.getClassLoader().getResource("icons/" + name);
        if (url == null) {
            return new ImageIcon();
        }
        // Nearest-neighbor keeps Finn / UI icons crisp (pixel Y2K)
        Image image = new ImageIcon(url).getImage().getScaledInstance(px, px, Image.SCALE_REPLICATE);
        return new ImageIcon(image);
    }

    public static void install() {
        FlatLightLaf.setup();
        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Button.background", CHROME_PRIMARY);
        UIManager.put("Button.foreground", TEXT_PRIMARY);
        UIManager.put("Table.background", BG_PANEL);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.alternateRowColor", BG_CANVAS);
        UIManager.put("Table.gridColor", TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground", CHROME_ACCENT);
        UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
        UIManager.put("TableHeader.background", CHROME_ACCENT);
        UIManager.put("TableHeader.foreground", TEXT_PRIMARY);
        UIManager.put("Table.font", vt(18));
        UIManager.put("TableHeader.font", vt(18));
        // Soft Y2K rounding (not harsh pixel squares)
        UIManager.put("Button.arc", 18);
        UIManager.put("Component.arc", 14);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("ProgressBar.arc", 10);
        UIManager.put("ScrollBar.arc", 10);
    }
}
