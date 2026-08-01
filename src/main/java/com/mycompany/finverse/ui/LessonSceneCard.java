package com.mycompany.finverse.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Themed lesson card — drifting coin dots, per-unit corner prop, progressive text reveal.
 */
public class LessonSceneCard extends JPanel {
    public enum Prop { JAR, SCALE, CHART, SHARE, RAINCOAT, PLAN, WATCH, TICKET, ROOM, DEFAULT }

    private final JLabel progress = new JLabel();
    private final RevealLabel prompt = new RevealLabel();
    private final JPanel northSlot = new JPanel(new java.awt.BorderLayout());
    private final JPanel centerSlot = new JPanel(new java.awt.BorderLayout());
    private final JPanel southSlot = new JPanel(new java.awt.BorderLayout());
    private int phase;
    private Prop prop = Prop.DEFAULT;
    private Runnable onSentenceReveal;

    public LessonSceneCard() {
        setOpaque(false);
        setLayout(new java.awt.BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 24, 20, 24));

        progress.setFont(FinverseTheme.vt(15));
        progress.setForeground(FinverseTheme.TEXT_SECONDARY);
        northSlot.setOpaque(false);
        centerSlot.setOpaque(false);
        southSlot.setOpaque(false);

        JPanel north = new JPanel(new java.awt.BorderLayout());
        north.setOpaque(false);
        north.add(progress, java.awt.BorderLayout.CENTER);
        north.add(northSlot, java.awt.BorderLayout.EAST);

        centerSlot.add(prompt, java.awt.BorderLayout.CENTER);

        add(north, java.awt.BorderLayout.NORTH);
        add(centerSlot, java.awt.BorderLayout.CENTER);
        add(southSlot, java.awt.BorderLayout.SOUTH);

        Timer t = new Timer(50, e -> {
            phase++;
            repaint();
        });
        t.start();
    }

    public JLabel progressLabel() {
        return progress;
    }

    public RevealLabel promptLabel() {
        return prompt;
    }

    public JPanel northSlot() {
        return northSlot;
    }

    public JPanel southSlot() {
        return southSlot;
    }

    public void setOnSentenceReveal(Runnable r) {
        this.onSentenceReveal = r;
    }

    public void setUnitProp(int unitId) {
        prop = switch (unitId) {
            case 1, 4 -> Prop.JAR;
            case 2 -> Prop.SHARE;
            case 3, 5 -> Prop.CHART;
            case 6 -> Prop.SCALE;
            case 7 -> Prop.CHART;
            case 8 -> Prop.RAINCOAT;
            case 9 -> Prop.PLAN;
            case 10 -> Prop.WATCH;
            case 11 -> Prop.TICKET;
            case 12 -> Prop.ROOM;
            default -> Prop.DEFAULT;
        };
        repaint();
    }

    public void revealPrompt(String htmlOrPlain) {
        prompt.reveal(stripHtml(htmlOrPlain), onSentenceReveal);
    }

    private static String stripHtml(String s) {
        if (s == null) return "";
        return s.replaceAll("(?i)<br\\s*/?>", "\n")
                .replaceAll("<[^>]+>", "")
                .replace("&nbsp;", " ")
                .trim();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int w = getWidth();
        int h = getHeight();
        // playground card (coins + vignette) — not a blank white sheet
        FinverseTextures.paintPlaygroundScene(g2, w, h, phase);
        // denser drifting coin field behind text
        for (int i = 0; i < 12; i++) {
            int x = (i * 61 + phase) % Math.max(1, w - 10);
            int y = (i * 47 + phase / 2) % Math.max(1, h - 10);
            FinverseTextures.paintCoin(g2, x, y, 4 + (i % 3), 90);
        }
        // per-unit prop (corner, readable)
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
        paintProp(g2, w - 88, h - 96, prop, phase);
        g2.setComposite(AlphaComposite.SrcOver);
        g2.dispose();
        super.paintComponent(g);
    }

    private static void paintProp(Graphics2D g, int x, int y, Prop prop, int phase) {
        int bob = (phase / 8) % 2;
        switch (prop) {
            case JAR -> {
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillRect(x + 8, y + 10 + bob, 36, 40);
                g.setColor(new Color(175, 230, 210));
                g.fillRect(x + 10, y + 12 + bob, 32, 36);
                g.setColor(FinverseTheme.ACCENT_GOLD);
                g.fillRect(x + 14, y + 28 + bob, 10, 6);
                g.fillRect(x + 26, y + 34 + bob, 10, 6);
                g.setColor(FinverseTheme.CHROME_PRIMARY);
                g.fillRect(x + 6, y + 6 + bob, 40, 10);
            }
            case SCALE -> {
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillRect(x + 24, y + 8, 4, 40);
                g.fillRect(x + 8, y + 20 + bob, 36, 3);
                g.setColor(FinverseTheme.ACCENT_GOLD);
                g.fillRect(x + 6, y + 24 + bob, 14, 10);
                g.fillRect(x + 32, y + 18 - bob, 14, 10);
            }
            case CHART -> {
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillRect(x + 6, y + 8, 48, 44);
                g.setColor(FinverseTheme.BG_CANVAS);
                g.fillRect(x + 8, y + 10, 44, 40);
                g.setColor(FinverseTheme.ACCENT_GAIN_DARK);
                int[] ys = {40, 32, 28, 22, 18, 12};
                for (int i = 0; i < ys.length - 1; i++) {
                    g.fillRect(x + 10 + i * 7, y + ys[i] + bob % 2, 7, 3);
                }
            }
            case SHARE -> {
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillRect(x + 10, y + 12, 40, 36);
                g.setColor(FinverseTheme.BG_PANEL);
                g.fillRect(x + 12, y + 14, 36, 32);
                g.setColor(FinverseTheme.BRAND_POP);
                g.fillRect(x + 16, y + 22, 24, 4);
                g.setColor(FinverseTheme.ACCENT_GOLD);
                g.fillRect(x + 34, y + 36, 8, 8);
            }
            case RAINCOAT -> {
                g.setColor(FinverseTheme.ACCENT_INFO);
                g.fillRect(x + 16, y + 14 + bob, 28, 36);
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillRect(x + 14, y + 10 + bob, 32, 8);
            }
            case PLAN -> {
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillRect(x + 12, y + 10, 36, 44);
                g.setColor(Color.WHITE);
                g.fillRect(x + 14, y + 12, 32, 40);
                g.setColor(FinverseTheme.ACCENT_LOSS);
                g.fillRect(x + 18, y + 28, 24, 3);
            }
            case WATCH -> {
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillOval(x + 14, y + 14 + bob, 32, 32);
                g.setColor(FinverseTheme.CHROME_ACCENT);
                g.fillOval(x + 18, y + 18 + bob, 24, 24);
            }
            case TICKET -> {
                g.setColor(FinverseTheme.ACCENT_GOLD);
                g.fillRect(x + 8, y + 18 + bob, 44, 24);
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.drawRect(x + 8, y + 18 + bob, 44, 24);
            }
            case ROOM -> {
                g.setColor(FinverseTheme.CHROME_ACCENT);
                g.fillRect(x + 10, y + 12, 40, 40);
                g.setColor(FinverseTheme.TEXT_PRIMARY);
                g.fillRect(x + 18, y + 20, 8, 24);
                g.fillRect(x + 34, y + 28, 8, 16);
            }
            default -> {
                g.setColor(FinverseTheme.ACCENT_GOLD);
                g.fillRect(x + 20, y + 22 + bob, 16, 16);
            }
        }
    }

    /** Progressive per-sentence fade-in for lesson text. */
    public static final class RevealLabel extends JLabel {
        private final List<String> lines = new ArrayList<>();
        private int shown;
        private float alpha = 1f;
        private Timer revealTimer;
        private Runnable onLine;

        RevealLabel() {
            setFont(FinverseTheme.vt(22));
            setForeground(FinverseTheme.TEXT_PRIMARY);
            setVerticalAlignment(TOP);
            setOpaque(false);
        }

        void reveal(String text, Runnable onLine) {
            this.onLine = onLine;
            if (revealTimer != null) {
                revealTimer.stop();
            }
            lines.clear();
            shown = 0;
            // split on sentence ends / newlines
            String[] raw = text.split("(?<=[.!?])\\s+|\\n+");
            for (String r : raw) {
                if (!r.isBlank()) {
                    lines.add(r.trim());
                }
            }
            if (lines.isEmpty()) {
                lines.add(text);
            }
            alpha = 0f;
            shown = 1;
            rebuildHtml();
            if (onLine != null) {
                onLine.run();
            }
            revealTimer = new Timer(40, e -> {
                alpha = Math.min(1f, alpha + 0.08f);
                if (alpha >= 1f && shown < lines.size()) {
                    shown++;
                    alpha = 0.15f;
                    rebuildHtml();
                    if (onLine != null) {
                        onLine.run();
                    }
                } else {
                    rebuildHtml();
                }
                if (alpha >= 1f && shown >= lines.size()) {
                    ((Timer) e.getSource()).stop();
                }
            });
            revealTimer.start();
        }

        private void rebuildHtml() {
            StringBuilder sb = new StringBuilder("<html><body style='width:420px;color:#3B3355'>");
            for (int i = 0; i < shown; i++) {
                sb.append(esc(lines.get(i)));
                if (i < shown - 1) {
                    sb.append("<br/><br/>");
                }
            }
            sb.append("</body></html>");
            setText(sb.toString());
            repaint();
        }

        private static String esc(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }
}
