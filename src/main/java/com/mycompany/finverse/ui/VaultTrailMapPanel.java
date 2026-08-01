package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.VaultCurriculum;
import com.mycompany.finverse.model.VaultTrail;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Vault Trail home — restored Coin Meadow look: wavy path, full unit hosts,
 * animated world, real chapter + lesson names (no anonymous numbered circles).
 */
public final class VaultTrailMapPanel extends JPanel {
    private static final int ROW_H = 118;
    private static final int TOP_PAD = 36;
    private static final int PIX = 2;

    private Trader trader;
    private final Consumer<VaultTrail.Unit> onOpenUnit;
    private final List<NodeHit> hits = new ArrayList<>();
    private int pulsePhase;

    public VaultTrailMapPanel(Trader trader, Consumer<VaultTrail.Unit> onOpenUnit) {
        this.trader = trader;
        this.onOpenUnit = onOpenUnit;
        setOpaque(true);
        setBackground(FinverseTheme.BG_CANVAS);
        setPreferredSize(new Dimension(720, TOP_PAD + VaultTrail.UNITS.size() * ROW_H + 100));

        new Timer(40, e -> {
            pulsePhase++;
            repaint();
        }).start();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                NodeHit hit = hitAt(e.getX(), e.getY());
                if (hit == null || !hit.open) {
                    return;
                }
                if (onOpenUnit != null) {
                    onOpenUnit.accept(hit.unit);
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                NodeHit hit = hitAt(e.getX(), e.getY());
                setCursor(hit != null && hit.open
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });
    }

    public void setTrader(Trader t) {
        this.trader = t;
        revalidate();
        repaint();
    }

    public void reload() {
        setPreferredSize(new Dimension(Math.max(640, getWidth()),
                TOP_PAD + VaultTrail.UNITS.size() * ROW_H + 100));
        revalidate();
        repaint();
    }

    public int currentNodeScrollY() {
        int idx = Math.min(Math.max(0, trader.getLearnerUnit()), VaultTrail.UNITS.size() - 1);
        return Math.max(0, TOP_PAD + idx * ROW_H - 60);
    }

    private NodeHit hitAt(int x, int y) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            NodeHit h = hits.get(i);
            if (h.contains(x, y)) {
                return h;
            }
        }
        return null;
    }

    private int centerX(int index, int width) {
        double t = index * 0.85;
        double base = width * 0.28;
        double wave = Math.sin(t) * (width * 0.28);
        return (int) (base + wave + width * 0.18);
    }

    private int centerY(int index) {
        return TOP_PAD + index * ROW_H + ROW_H / 2;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        // Full living background (sky, hills, coins, jars, charts, ticker…)
        PixelVaultScene.paintWorldBase(g2, w, h, pulsePhase);
        PixelVaultScene.paintFinanceAtmosphere(g2, w, h, pulsePhase);

        for (int y = 160; y < h; y += ROW_H) {
            PixelVaultScene.paintSoftGroundBand(g2, w, y + 40, pulsePhase);
        }

        paintBrokenTrail(g2, w);

        for (int i = 0; i < VaultTrail.UNITS.size(); i++) {
            int cx = centerX(i, w);
            int cy = centerY(i) + 18;
            int sway = (int) (Math.sin(pulsePhase * 0.09 + i) * 2);
            PixelVaultScene.paintPathEdgeFlora(g2, cx, cy, true, sway, pulsePhase, i * 3);
            PixelVaultScene.paintPathEdgeFlora(g2, cx, cy, false, -sway, pulsePhase, i * 3 + 1);
        }

        hits.clear();
        for (int i = 0; i < VaultTrail.UNITS.size(); i++) {
            paintSectionBanner(g2, w, i);
            paintNode(g2, w, i, VaultTrail.UNITS.get(i));
        }

        PixelVaultScene.paintSoftGroundBand(g2, w, h - 14, pulsePhase + 20);
        g2.dispose();
    }

    /** Chapter label when a new section starts (Rookie / Explorer / …). */
    private void paintSectionBanner(Graphics2D g2, int w, int index) {
        VaultTrail.Unit unit = VaultTrail.UNITS.get(index);
        VaultCurriculum.Section sec = VaultCurriculum.sectionForUnit(unit.id());
        if (unit.id() != sec.firstUnitId()) {
            return;
        }
        int y = centerY(index) - ROW_H / 2 + 4;
        g2.setColor(new Color(255, 255, 255, 170));
        g2.fillRoundRect(12, y, Math.min(280, w - 24), 28, 10, 10);
        g2.setColor(FinverseTheme.TEXT_PRIMARY);
        g2.drawRoundRect(12, y, Math.min(280, w - 24), 28, 10, 10);
        g2.setFont(FinverseTheme.pressStart(9));
        g2.setColor(FinverseTheme.BRAND_POP);
        g2.drawString("CH. " + sec.id() + "  " + sec.name().toUpperCase(), 20, y + 12);
        g2.setFont(FinverseTheme.vt(13));
        g2.setColor(FinverseTheme.TEXT_SECONDARY);
        String blurb = sec.blurb();
        if (blurb.length() > 42) {
            blurb = blurb.substring(0, 40) + "..";
        }
        g2.drawString(blurb, 20, y + 24);
    }

    private void paintBrokenTrail(Graphics2D g2, int w) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D soft = new Path2D.Float();
        for (int i = 0; i < VaultTrail.UNITS.size(); i++) {
            int x = centerX(i, w);
            int y = centerY(i) + 18;
            if (i == 0) {
                soft.moveTo(x, y);
            } else {
                int px = centerX(i - 1, w);
                int py = centerY(i - 1) + 18;
                soft.curveTo(px, py + 20, (px + x) / 2.0, y - 20, x, y);
            }
        }
        g2.setStroke(new BasicStroke(20f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(196, 160, 110, 90));
        g2.draw(soft);

        // gentle wave shimmer along the path
        g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                8f, new float[]{10f, 8f}, pulsePhase % 18));
        g2.setColor(new Color(255, 240, 180, 140));
        g2.draw(soft);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        for (int i = 0; i < VaultTrail.UNITS.size(); i++) {
            int x = centerX(i, w);
            int y = centerY(i) + 18;
            g2.setColor(FinverseTheme.TEXT_PRIMARY);
            g2.fillRect(x - 16, y - 7, 32, 14);
            g2.setColor(new Color(222, 184, 135));
            g2.fillRect(x - 14, y - 5, 28, 10);
            g2.setColor(new Color(235, 210, 170));
            g2.fillRect(x - 10, y - 3, 20, 4);
            if (i < VaultTrail.UNITS.size() - 1) {
                int nx = centerX(i + 1, w);
                int ny = centerY(i + 1) + 18;
                int mx = (x + nx) / 2;
                int my = (y + ny) / 2;
                g2.setColor(Color.decode("#C9DFC4"));
                g2.fillRect(mx - 4, my - 3, 8, 6);
            }
        }

        int cleared = trader == null ? 0 : trader.getLearnerUnit();
        if (cleared > 0) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Path2D done = new Path2D.Float();
            int last = Math.min(cleared - 1, VaultTrail.UNITS.size() - 1);
            for (int i = 0; i <= last; i++) {
                int x = centerX(i, w);
                int y = centerY(i) + 18;
                if (i == 0) {
                    done.moveTo(x, y);
                } else {
                    int px = centerX(i - 1, w);
                    int py = centerY(i - 1) + 18;
                    done.curveTo(px, py + 16, (px + x) / 2.0, y - 16, x, y);
                }
            }
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    8f, new float[]{6f, 6f}, pulsePhase % 12));
            g2.setColor(FinverseTheme.ACCENT_GOLD);
            g2.draw(done);
        }
    }

    private void paintNode(Graphics2D g2, int w, int index, VaultTrail.Unit unit) {
        boolean done = trader != null && trader.getLearnerUnit() >= unit.id();
        boolean current = trader != null && trader.getLearnerUnit() + 1 == unit.id();
        boolean open = trader != null && VaultTrail.isAccessible(trader, unit.id());

        int cx = centerX(index, w);
        int cy = centerY(index);
        int bob = current ? (int) (Math.sin(pulsePhase * 0.22) * 4) : (int) (Math.sin(pulsePhase * 0.1 + index) * 1);
        int my = cy + bob - 8;

        // Expanding pulse ring on the playable node
        if (current) {
            int grow = 2 + (pulsePhase % 16) / 2;
            g2.setColor(new Color(252, 225, 138, Math.max(40, 140 - grow * 6)));
            g2.fillOval(cx - 30 - grow, my - 38 - grow, 60 + grow * 2, 76 + grow * 2);
            g2.setColor(FinverseTheme.ACCENT_GOLD);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - 28, my - 36, 56, 72);
        }

        g2.setColor(new Color(80, 60, 40, 40));
        g2.fillOval(cx - 16, cy + 22, 32, 8);

        PixelBuddy.paintUnit(g2, unit.id(), cx, my + 12, PIX, !open && !done, pulsePhase);

        int halfW = 7 * PIX;
        int halfH = 10 * PIX;
        if (done) {
            PixelStarBadge.paint(g2, cx + halfW + 2, my - halfH + 6, 2, FinverseTheme.ACCENT_GOLD);
        }

        PixelBuddy.Spec spec = PixelBuddy.forUnit(unit.id());
        String host = PixelBuddy.hostName(spec);
        VaultCurriculum.Section sec = VaultCurriculum.sectionForUnit(unit.id());

        int plateW = current ? 200 : 168;
        int plateH = current ? 44 : 36;
        int plateX = Math.max(4, Math.min(w - plateW - 4, cx - plateW / 2));
        int plateY = my + halfH + 8;

        g2.setColor(open || done ? FinverseTheme.BG_PANEL : new Color(230, 228, 236));
        g2.fillRoundRect(plateX, plateY, plateW, plateH, 8, 8);
        g2.setColor(current ? FinverseTheme.ACCENT_GOLD
                : done ? FinverseTheme.ACCENT_GAIN
                : FinverseTheme.TEXT_PRIMARY);
        g2.setStroke(new BasicStroke(current ? 2.5f : 1.5f));
        g2.drawRoundRect(plateX, plateY, plateW, plateH, 8, 8);

        g2.setFont(FinverseTheme.pressStart(8));
        g2.setColor(FinverseTheme.TEXT_PRIMARY);
        String title = unit.id() + ". " + unit.title();
        if (title.length() > (current ? 22 : 18)) {
            title = title.substring(0, current ? 20 : 16) + "..";
        }
        g2.drawString(title, plateX + 6, plateY + 13);

        g2.setFont(FinverseTheme.vt(13));
        g2.setColor(FinverseTheme.BRAND_POP);
        String status = done ? "cleared" : current ? "▶ play now" : open ? "open" : "locked";
        g2.drawString(status + "  ·  " + host, plateX + 6, plateY + 26);

        if (current) {
            g2.setColor(FinverseTheme.TEXT_SECONDARY);
            String line = sec.name() + " — " + unit.blurb();
            if (line.length() > 34) {
                line = line.substring(0, 32) + "..";
            }
            g2.drawString(line, plateX + 6, plateY + 38);
        }

        hits.add(new NodeHit(unit, open || done,
                cx - halfW - 4, my - halfH - 4, halfW * 2 + 8, halfH * 2 + 10,
                plateX, plateY, plateW, plateH));
    }

    private record NodeHit(VaultTrail.Unit unit, boolean open,
                           int mx, int my, int mw, int mh,
                           int cx, int cy, int cw, int ch) {
        boolean contains(int x, int y) {
            return (x >= mx && x <= mx + mw && y >= my && y <= my + mh)
                    || (x >= cx && x <= cx + cw && y >= cy && y <= cy + ch);
        }
    }
}
