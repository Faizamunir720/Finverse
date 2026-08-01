package com.mycompany.finverse.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Per-unit Vault Crew host — large full-body PixelBuddy beside lesson text.
 * Research pattern (Duolingo World Characters): host lives in the exercise,
 * reacts to right/wrong with gesture + face, and carries a short lore card.
 */
public class VaultCrewHostPanel extends JPanel {
    /** Trail map uses scale 2; lesson host is ~3.5× that so emotions read. */
    public static final int LESSON_SCALE = 7;

    private final JLabel nameTag = new JLabel(" ");
    private final JLabel loreTag = new JLabel(" ");
    private final JLabel bubble = new JLabel(" ");
    private final HostCanvas canvas = new HostCanvas();

    private PixelBuddy.Spec host = PixelBuddy.forUnit(1);
    private PixelBuddy.Spec cameo;
    private boolean showCameo;
    private int cameoTicks;
    private PixelBuddy.Gesture gesture = PixelBuddy.Gesture.IDLE;
    private int gestureTicks;
    private int phase;
    private Color stageTint = FinverseTheme.CHROME_PRIMARY_LIGHT;

    public VaultCrewHostPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(6, 6));
        setBorder(new EmptyBorder(4, 8, 4, 4));
        setPreferredSize(new Dimension(320, 0));

        nameTag.setFont(FinverseTheme.pressStart(9));
        nameTag.setForeground(FinverseTheme.BRAND_POP);
        nameTag.setHorizontalAlignment(SwingConstants.CENTER);

        loreTag.setFont(FinverseTheme.vt(14));
        loreTag.setForeground(FinverseTheme.TEXT_SECONDARY);
        loreTag.setHorizontalAlignment(SwingConstants.CENTER);

        bubble.setFont(FinverseTheme.vt(16));
        bubble.setForeground(FinverseTheme.TEXT_PRIMARY);
        bubble.setHorizontalAlignment(SwingConstants.CENTER);
        bubble.setOpaque(true);
        bubble.setBackground(FinverseTheme.BG_PANEL);
        bubble.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 3),
                new EmptyBorder(10, 12, 10, 12)));

        canvas.setPreferredSize(new Dimension(300, 280));
        canvas.setOpaque(false);
        canvas.setMinimumSize(new Dimension(260, 240));

        JPanel north = new JPanel(new BorderLayout(0, 4));
        north.setOpaque(false);
        north.add(nameTag, BorderLayout.NORTH);
        north.add(loreTag, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        add(bubble, BorderLayout.SOUTH);

        Timer anim = new Timer(45, e -> {
            phase++;
            if (gestureTicks > 0) {
                gestureTicks--;
                if (gestureTicks == 0) {
                    gesture = PixelBuddy.Gesture.IDLE;
                    stageTint = FinverseTheme.CHROME_PRIMARY_LIGHT;
                }
            }
            if (cameoTicks > 0) {
                cameoTicks--;
                if (cameoTicks == 0) {
                    showCameo = false;
                }
            }
            canvas.repaint();
        });
        anim.start();
    }

    public void bindUnit(int unitId) {
        host = PixelBuddy.forUnit(unitId);
        Integer cameoId = PixelBuddy.cameoUnitId(unitId);
        cameo = cameoId != null ? PixelBuddy.forUnit(cameoId) : null;
        showCameo = false;
        cameoTicks = 0;
        gesture = PixelBuddy.Gesture.IDLE;
        stageTint = FinverseTheme.CHROME_PRIMARY_LIGHT;
        String trait = PixelBuddy.traitWord(unitId);
        String title = PixelBuddy.hostName(host);
        nameTag.setText(trait != null
                ? (title + " · " + trait).toUpperCase()
                : title.toUpperCase());
        nameTag.setForeground(traitColor(trait));
        String lore = PixelBuddy.lore(unitId);
        loreTag.setText("<html><center style='width:280px'><i>" + lore + "</i></center></html>");
        say("I'm your host for this window — let's learn.");
        gesturePoint();
    }

    public void flashCameo() {
        if (cameo == null) {
            return;
        }
        showCameo = true;
        cameoTicks = 100;
        String line = "Cameo! " + PixelBuddy.hostName(cameo) + ": \"You've got this — I taught a piece of this.\"";
        bubble.setText("<html><center style='width:260px'>" + line + "</center></html>");
    }

    public void say(String line) {
        if (line == null || line.isBlank()) {
            line = host.vibe();
        }
        String trait = PixelBuddy.traitWord(host.unitId());
        String voiced = trait != null ? traitVoice(trait, line) : line;
        String shortLine = voiced.length() > 140 ? voiced.substring(0, 137) + "…" : voiced;
        bubble.setText("<html><center style='width:260px'>" + shortLine + "</center></html>");
        bubble.setForeground(traitColor(trait));
        bubble.setBackground(FinverseTheme.BG_PANEL);
        bubble.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 3),
                new EmptyBorder(10, 12, 10, 12)));
    }

    /** Wrong answer — shake + teach (corrective feedback, not punishment). */
    public void reactWrong(String teach) {
        gesture = PixelBuddy.Gesture.SHAKE;
        gestureTicks = 40;
        stageTint = new Color(244, 151, 142, 120);
        bubble.setBackground(new Color(255, 236, 232));
        bubble.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(FinverseTheme.ACCENT_LOSS, 3),
                new EmptyBorder(10, 12, 10, 12)));
        say(teach != null && !teach.isBlank()
                ? "Not quite — " + teach
                : "Not quite — try again. Mistakes are practice.");
    }

    /** Correct answer — cheer + sparkles. */
    public void reactRight(String line) {
        gesture = PixelBuddy.Gesture.CHEER;
        gestureTicks = 45;
        stageTint = new Color(143, 227, 192, 120);
        bubble.setBackground(new Color(232, 255, 242));
        bubble.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(FinverseTheme.ACCENT_GAIN, 3),
                new EmptyBorder(10, 12, 10, 12)));
        say(line != null ? line : "Yes!");
    }

    public void gestureNod() {
        gesture = PixelBuddy.Gesture.NOD;
        gestureTicks = 28;
    }

    public void gesturePoint() {
        gesture = PixelBuddy.Gesture.POINT;
        gestureTicks = 36;
    }

    public void gestureCelebrate() {
        gesture = PixelBuddy.Gesture.CELEBRATE;
        gestureTicks = 60;
        stageTint = new Color(252, 225, 138, 140);
    }

    private static Color traitColor(String trait) {
        if (trait == null) {
            return FinverseTheme.TEXT_PRIMARY;
        }
        return switch (trait) {
            case "cheerful" -> FinverseTheme.ACCENT_GOLD_DARK;
            case "no-nonsense" -> FinverseTheme.TEXT_PRIMARY;
            case "playful" -> FinverseTheme.CHROME_PRIMARY;
            case "brave" -> FinverseTheme.ACCENT_INFO;
            case "calm" -> Color.decode("#5EC4A0");
            default -> FinverseTheme.TEXT_PRIMARY;
        };
    }

    private static String traitVoice(String trait, String line) {
        return switch (trait) {
            case "cheerful" -> line.endsWith("!") ? line : line + "!";
            case "no-nonsense" -> line.replace('!', '.').trim();
            case "playful" -> line;
            case "brave" -> line;
            case "calm" -> line.toLowerCase().startsWith("easy") ? line : "Easy… " + line;
            default -> line;
        };
    }

    private final class HostCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int w = getWidth();
            int h = getHeight();
            // soft vignette / spotlight (not a flat solid stage rectangle)
            int cx = w / 2;
            int cy = h / 2 + 10;
            int rx = Math.max(40, w / 2 - 8);
            int ry = Math.max(50, h / 2 - 4);
            for (int i = 6; i >= 0; i--) {
                float t = i / 6f;
                int a = (int) (18 + t * 55);
                Color tint = stageTint.getAlpha() > 0 ? stageTint : FinverseTheme.CHROME_PRIMARY_LIGHT;
                g2.setColor(new Color(tint.getRed(), tint.getGreen(), tint.getBlue(), a));
                int ox = (int) (rx * (0.55 + 0.45 * t));
                int oy = (int) (ry * (0.55 + 0.45 * t));
                g2.fillOval(cx - ox, cy - oy, ox * 2, oy * 2);
            }
            // warm floor glow under feet
            g2.setColor(new Color(
                    FinverseTheme.ACCENT_GOLD.getRed(),
                    FinverseTheme.ACCENT_GOLD.getGreen(),
                    FinverseTheme.ACCENT_GOLD.getBlue(), 90));
            g2.fillOval(cx - 52, h - 42, 104, 22);
            // floating coin particles for life
            g2.setColor(FinverseTheme.ACCENT_GOLD_DARK);
            for (int i = 0; i < 5; i++) {
                int px = 20 + (i * 55 + phase * 2) % Math.max(1, w - 40);
                int py = 16 + (int) (Math.sin((phase + i * 20) * 0.08) * 8) + i * 6;
                g2.fillRect(px, py, 6, 6);
            }
            PixelBuddy.paint(g2, host, cx, cy, LESSON_SCALE, false, phase, gesture);
            if (showCameo && cameo != null) {
                PixelBuddy.paint(g2, cameo, 48, h - 70, 3, false, phase, PixelBuddy.Gesture.IDLE);
            }
            g2.dispose();
        }
    }
}
