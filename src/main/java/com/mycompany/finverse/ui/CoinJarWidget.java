package com.mycompany.finverse.ui;

import com.mycompany.finverse.service.CoinSkinService;
import com.mycompany.finverse.service.CoinSkinService.Skin;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Interactive coin jar — layered glass, fill level, shine sweep, lid bounce,
 * click-jiggle. Inspired by savings-app piggy banks: visible fill + deposit delight.
 */
public class CoinJarWidget extends JPanel {
    private enum Anim { IDLE, DROP, HOP_OUT, DULL, JIGGLE }

    private static final class Coin {
        double x, y, vy;
        boolean dull;
        int dullTicks;
        double spin;
    }

    private final List<Coin> coins = new ArrayList<>();
    private Skin skin = Skin.CLASSIC;
    private Anim anim = Anim.IDLE;
    private int animTicks;
    private int phase;
    private int lidBounce;
    private int shine;
    private ImageIcon coinIcon = FinverseTheme.loadIcon("coin_classic.png", 18);

    public CoinJarWidget() {
        setOpaque(false);
        setPreferredSize(new Dimension(200, 220));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Tap the jar — it jiggles. Deposit to watch coins drop in.");
        rebuildCoins(6);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                playJiggle();
            }
        });
        Timer t = new Timer(33, e -> tick());
        t.start();
    }

    public void setSkin(Skin skin) {
        this.skin = skin == null ? Skin.CLASSIC : skin;
        coinIcon = FinverseTheme.loadIcon(CoinSkinService.icon(this.skin), 18);
        repaint();
    }

    public void setBalanceVisual(java.math.BigDecimal balance) {
        int n = 3;
        if (balance != null) {
            double v = balance.doubleValue();
            if (v >= 5000) n = 14;
            else if (v >= 2000) n = 11;
            else if (v >= 500) n = 9;
            else if (v >= 100) n = 7;
            else if (v > 0) n = 5;
            else n = 2;
        }
        rebuildCoins(n);
    }

    public void playDeposit() {
        anim = Anim.DROP;
        animTicks = 0;
        lidBounce = 18;
        for (int i = 0; i < 4; i++) {
            Coin c = new Coin();
            c.x = 55 + ThreadLocalRandom.current().nextInt(50);
            c.y = -12 - i * 16;
            c.vy = 2.4 + i * 0.35;
            c.spin = ThreadLocalRandom.current().nextDouble();
            coins.add(c);
        }
        while (coins.size() > 16) coins.remove(0);
    }

    public void playWithdraw() {
        anim = Anim.HOP_OUT;
        animTicks = 0;
        lidBounce = 12;
        int hops = Math.min(3, coins.size());
        for (int i = 0; i < hops; i++) {
            Coin c = coins.get(coins.size() - 1 - i);
            c.vy = -5.0 - i;
        }
    }

    public void playLossDull() {
        anim = Anim.DULL;
        animTicks = 0;
        int n = Math.min(4, coins.size());
        for (int i = 0; i < n; i++) {
            coins.get(i).dull = true;
            coins.get(i).dullTicks = 40;
        }
    }

    public void playJiggle() {
        if (anim == Anim.DROP || anim == Anim.HOP_OUT) return;
        anim = Anim.JIGGLE;
        animTicks = 0;
        lidBounce = 10;
        for (Coin c : coins) {
            c.x += ThreadLocalRandom.current().nextInt(5) - 2;
            c.y += ThreadLocalRandom.current().nextInt(3) - 1;
        }
    }

    private void rebuildCoins(int n) {
        coins.clear();
        for (int i = 0; i < n; i++) {
            Coin c = new Coin();
            c.x = 48 + (i % 4) * 22 + ThreadLocalRandom.current().nextInt(4);
            c.y = 130 - (i / 4) * 16 - ThreadLocalRandom.current().nextInt(3);
            c.spin = i * 0.2;
            coins.add(c);
        }
        repaint();
    }

    private void tick() {
        phase++;
        animTicks++;
        shine = (shine + 1) % 120;
        if (lidBounce > 0) lidBounce--;

        for (Coin c : coins) {
            if (c.dull && c.dullTicks > 0) {
                c.dullTicks--;
                if (c.dullTicks == 0) c.dull = false;
            }
            c.spin += 0.05;
            if (anim == Anim.DROP && c.y < 130) {
                c.y += c.vy;
                c.x += Math.sin(c.spin) * 0.4;
                if (c.y > 135) c.y = 135 - ThreadLocalRandom.current().nextInt(10);
            }
            if (anim == Anim.HOP_OUT) {
                c.y += c.vy;
                c.vy += 0.38;
            }
            if (anim == Anim.JIGGLE) {
                c.x += Math.sin(animTicks + c.spin) * 0.8;
            }
        }
        if (anim == Anim.HOP_OUT && animTicks > 28) {
            anim = Anim.IDLE;
            coins.removeIf(c -> c.y < 40);
            for (Coin c : coins) {
                if (c.y < 90) c.y = 118 + ThreadLocalRandom.current().nextInt(12);
                c.vy = 0;
            }
        }
        if (anim == Anim.DROP && animTicks > 40) {
            anim = Anim.IDLE;
            for (Coin c : coins) {
                if (c.y < 90) c.y = 122;
                c.vy = 0;
            }
        }
        if (anim == Anim.DULL && animTicks > 45) anim = Anim.IDLE;
        if (anim == Anim.JIGGLE && animTicks > 22) anim = Anim.IDLE;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int shake = anim == Anim.JIGGLE ? ((animTicks / 2) % 2 == 0 ? 3 : -3) : 0;
        int lidY = 48 - Math.min(10, lidBounce);

        // shadow oval
        g2.setColor(new Color(59, 51, 85, 40));
        g2.fillOval(36 + shake, h - 28, w - 72, 16);

        // glass body layers
        g2.setColor(new Color(160, 200, 230, 90));
        g2.fillRoundRect(30 + shake, 56, w - 60, h - 86, 22, 22);
        g2.setColor(new Color(200, 230, 245, 140));
        g2.fillRoundRect(34 + shake, 60, w - 68, h - 96, 18, 18);
        // fill level tint (more coins → higher mint wash)
        int fill = Math.min(120, 30 + coins.size() * 8);
        g2.setColor(new Color(143, 227, 192, fill / 3));
        g2.fillRoundRect(36 + shake, 70 + (14 - Math.min(14, coins.size())) * 4,
                w - 72, h - 110, 14, 14);

        g2.setColor(FinverseTheme.TEXT_PRIMARY);
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(30 + shake, 56, w - 60, h - 86, 22, 22);

        // left glass highlight strip
        g2.setColor(new Color(255, 255, 255, 90));
        g2.fillRoundRect(36 + shake, 64, 8, h - 110, 8, 8);

        // moving shine sweep
        int sx = 40 + shake + (shine * (w - 90) / 120);
        g2.setColor(new Color(255, 255, 255, 50));
        g2.fillRect(sx, 62, 10, h - 100);

        // rim / lid
        g2.setColor(FinverseTheme.CHROME_PRIMARY);
        g2.fillRoundRect(24 + shake, lidY, w - 48, 22, 12, 12);
        g2.setColor(FinverseTheme.CHROME_PRIMARY_LIGHT);
        g2.fillRoundRect(28 + shake, lidY + 3, w - 56, 8, 8, 8);
        g2.setColor(FinverseTheme.TEXT_PRIMARY);
        g2.drawRoundRect(24 + shake, lidY, w - 48, 22, 12, 12);
        // lid knob
        g2.setColor(FinverseTheme.ACCENT_GOLD);
        g2.fillOval(w / 2 - 8 + shake, lidY - 6, 16, 12);
        g2.setColor(FinverseTheme.TEXT_PRIMARY);
        g2.drawOval(w / 2 - 8 + shake, lidY - 6, 16, 12);

        // coins
        for (Coin c : coins) {
            int cx = (int) c.x + shake;
            int cy = (int) c.y;
            if (coinIcon != null && coinIcon.getImage() != null) {
                if (c.dull) {
                    g2.drawImage(toDull(coinIcon), cx, cy, null);
                } else {
                    g2.drawImage(coinIcon.getImage(), cx, cy, 18, 18, null);
                }
            } else {
                g2.setColor(c.dull ? Color.GRAY : FinverseTheme.ACCENT_GOLD);
                g2.fillOval(cx, cy, 16, 16);
            }
        }

        // sparkles when depositing
        if (anim == Anim.DROP || lidBounce > 0) {
            g2.setColor(FinverseTheme.ACCENT_GOLD);
            for (int i = 0; i < 5; i++) {
                int px = 50 + (i * 22 + phase) % (w - 90);
                int py = 70 + (i * 13 + phase / 2) % 40;
                g2.fillRect(px + shake, py, 3, 3);
            }
        }

        g2.setFont(FinverseTheme.vt(15));
        g2.setColor(FinverseTheme.TEXT_SECONDARY);
        g2.drawString("coin jar · tap me", 42, h - 6);
        g2.dispose();
    }

    private BufferedImage toDull(ImageIcon icon) {
        int iw = 18, ih = 18;
        BufferedImage bi = new BufferedImage(iw, ih, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bi.createGraphics();
        g.drawImage(icon.getImage(), 0, 0, iw, ih, null);
        for (int y = 0; y < ih; y++) {
            for (int x = 0; x < iw; x++) {
                int rgb = bi.getRGB(x, y);
                int a = (rgb >> 24) & 0xff;
                if (a == 0) continue;
                int r = (rgb >> 16) & 0xff;
                int gr = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                int gray = (r + gr + b) / 3;
                bi.setRGB(x, y, (a << 24) | (gray << 16) | (gray << 8) | gray);
            }
        }
        g.dispose();
        return bi;
    }
}
