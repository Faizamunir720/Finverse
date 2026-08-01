package com.mycompany.finverse.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Post-unit coach: dim the UI, spotlight one control, Finn speaks.
 * Research: guided practice in the real screen after a lesson (Capiwise / flow tutorials).
 */
public final class CoachOverlay extends JComponent {
    public record Mission(String cardKey, String finnLine, Supplier<JComponent> target) {}

    private final JFrame frame;
    private final JComponent target;
    private final String message;
    private final Runnable onDone;
    private final JLabel bubble = new JLabel();
    private final JButton skip = PixelButton.goldButton("Got it");
    private final JLabel finnIcon = new JLabel();
    private boolean done;
    private Timer pulse;
    private int pulsePhase;

    private CoachOverlay(JFrame frame, JComponent target, String message, Runnable onDone) {
        this.frame = frame;
        this.target = target;
        this.message = message;
        this.onDone = onDone;
        setOpaque(false);
        setLayout(null);

        finnIcon.setIcon(PixelFinn.toIcon(
                com.mycompany.finverse.service.FinnCompanionService.Mood.HAPPY, 72));
        bubble.setOpaque(true);
        bubble.setBackground(FinverseTheme.BG_PANEL);
        bubble.setForeground(FinverseTheme.TEXT_PRIMARY);
        bubble.setFont(FinverseTheme.vt(18));
        bubble.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 2),
                javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        bubble.setText("<html><body style='width:220px'>" + message + "</body></html>");

        skip.addActionListener(e -> finish(false));
        skip.setVisible(false); // appear after a few seconds so the spotlight is tried first

        add(finnIcon);
        add(bubble);
        add(skip);

        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (done) return;
                Point p = e.getPoint();
                if (hitSkip(p)) return;
                if (hitTarget(p)) {
                    finish(true);
                }
                // else blocked — ignore
            }
        });

        Timer showSkip = new Timer(8_000, e -> skip.setVisible(true));
        showSkip.setRepeats(false);
        showSkip.start();

        // Auto-end after ~60s (lock window)
        Timer auto = new Timer(60_000, e -> finish(false));
        auto.setRepeats(false);
        auto.start();

        pulse = new Timer(80, e -> {
            pulsePhase++;
            layoutChrome();
            repaint();
        });
        pulse.start();
    }

    public static void show(JFrame frame, JComponent target, String message, Runnable onDone) {
        if (frame == null || target == null) {
            if (onDone != null) onDone.run();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            CoachOverlay overlay = new CoachOverlay(frame, target, message, onDone);
            frame.setGlassPane(overlay);
            overlay.setVisible(true);
            overlay.layoutChrome();
            overlay.revalidate();
            overlay.repaint();
        });
    }

    private boolean hitTarget(Point p) {
        Rectangle r = targetRect();
        return r != null && r.contains(p);
    }

    private boolean hitSkip(Point p) {
        return skip.isVisible() && skip.getBounds().contains(p);
    }

    private Rectangle targetRect() {
        if (target == null || !target.isShowing()) return null;
        Point tp = SwingUtilities.convertPoint(target, 0, 0, this);
        return new Rectangle(tp.x - 6, tp.y - 6, target.getWidth() + 12, target.getHeight() + 12);
    }

    private void layoutChrome() {
        Rectangle r = targetRect();
        int bx = 24;
        int by = getHeight() - 160;
        if (r != null) {
            bx = Math.min(getWidth() - 280, Math.max(16, r.x));
            by = Math.max(16, r.y - 130);
            if (by < 16) by = Math.min(getHeight() - 160, r.y + r.height + 16);
        }
        finnIcon.setBounds(bx, by, 80, 80);
        bubble.setBounds(bx + 78, by + 8, 240, 90);
        skip.setBounds(bx + 78, by + 100, 120, 36);
    }

    private void finish(boolean clickTarget) {
        if (done) return;
        done = true;
        if (pulse != null) pulse.stop();
        setVisible(false);
        frame.setGlassPane(new JComponent() {});
        frame.getGlassPane().setVisible(false);
        if (clickTarget && target instanceof JButton b) {
            SwingUtilities.invokeLater(b::doClick);
        } else if (clickTarget && target != null) {
            target.requestFocusInWindow();
        }
        if (onDone != null) onDone.run();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Rectangle r = targetRect();
        java.awt.geom.Area dim = new java.awt.geom.Area(new Rectangle(0, 0, getWidth(), getHeight()));
        if (r != null) {
            dim.subtract(new java.awt.geom.Area(new java.awt.geom.RoundRectangle2D.Float(
                    r.x, r.y, r.width, r.height, 12, 12)));
        }
        g2.setColor(new Color(40, 30, 55, 170));
        g2.fill(dim);

        if (r != null) {
            int grow = (pulsePhase % 10) < 5 ? 2 : 0;
            g2.setColor(FinverseTheme.ACCENT_GOLD);
            g2.setStroke(new java.awt.BasicStroke(3f + grow));
            g2.drawRoundRect(r.x - grow, r.y - grow, r.width + grow * 2, r.height + grow * 2, 12, 12);
            g2.setFont(FinverseTheme.pressStart(8));
            g2.setColor(FinverseTheme.BRAND_POP);
            g2.drawString("TAP HERE", r.x, Math.max(12, r.y - 8));
        }
        g2.dispose();
    }

    /** Missions keyed by completed Vault unit id. */
    public static Mission missionForUnit(int unitId,
                                         Supplier<JComponent> walletDeposit,
                                         Supplier<JComponent> tradeBuy,
                                         Supplier<JComponent> chartsFocus,
                                         Supplier<JComponent> ordersStop,
                                         Supplier<JComponent> watchAdd,
                                         Supplier<JComponent> optionsBuy) {
        return switch (unitId) {
            case 1 -> new Mission("wallet",
                    "Wallet unlocked! Tap the glowing button — that's how you add coins to your jar.",
                    walletDeposit);
            case 4 -> new Mission("trade",
                    "Trade Gym unlocked! Tap Buy — pick a row first if you need to, then press the glow.",
                    tradeBuy);
            case 7 -> new Mission("analytics",
                    "Charts unlocked! Look here — this drawing is your money story over time.",
                    chartsFocus);
            case 9 -> new Mission("orders",
                    "Orders unlocked! Tap STOP_LOSS — that's your safety-net plan button.",
                    ordersStop);
            case 10 -> new Mission("watchlist",
                    "Watchlist unlocked! Tap Add symbol to scout without spending coins.",
                    watchAdd);
            case 11 -> new Mission("options",
                    "Options unlocked! Tap Buy option for a tiny practice ticket — advanced tasting only.",
                    optionsBuy);
            default -> null;
        };
    }
}
