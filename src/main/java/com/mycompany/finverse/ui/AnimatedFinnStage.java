package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.FinnCompanionService;
import com.mycompany.finverse.service.FinnCompanionService.Mood;
import com.mycompany.finverse.service.FinnCompanionService.Stage;
import com.mycompany.finverse.service.MarketHoursService;
import com.mycompany.finverse.service.RiskAnalyticsService;
import com.mycompany.finverse.service.TradingService;
import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Persistent Finn chrome — pixel bible coin with continuous mood, idle bob/blink,
 * inactivity fidgets, and click delight (fact / wink / bounce). Not a lesson host.
 */
public class AnimatedFinnStage extends JPanel {
    private static volatile long lastUserActivityMs = System.currentTimeMillis();

    static {
        Toolkit.getDefaultToolkit().addAWTEventListener(
                e -> lastUserActivityMs = System.currentTimeMillis(),
                AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);
    }

    private final JLabel bubble = new JLabel(" ");
    private final JLabel stageTag = new JLabel(" ");
    private final JPanel portrait = new PortraitCanvas();
    private final TradingService trading = new TradingService();
    private final RiskAnalyticsService risk = new RiskAnalyticsService();
    private final int portraitPx;
    private final boolean chromeOnly;

    private int phase;
    private boolean blink;
    private int blinkTicks;
    private int blinkCooldown = 80;
    private double squash = 1.0;
    private String fidget; // lookLeft | lookRight | stretch | yawn | wink
    private int fidgetTicks;
    private int fidgetCooldown = 500; // ~25s at 50ms
    private String forcedLine;
    private Mood forcedMood;
    private Stage currentStage = Stage.COPPER;
    private Mood currentMood = Mood.CALM;

    public AnimatedFinnStage() {
        this(140, false);
    }

    public AnimatedFinnStage(int portraitPx) {
        this(portraitPx, false);
    }

    public AnimatedFinnStage(int portraitPx, boolean chromeOnly) {
        this.portraitPx = portraitPx;
        this.chromeOnly = chromeOnly;
        setOpaque(false);
        setLayout(new BorderLayout(6, 4));
        setBorder(new EmptyBorder(chromeOnly ? 2 : 8, chromeOnly ? 2 : 8,
                chromeOnly ? 2 : 8, chromeOnly ? 2 : 8));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setToolTipText("Tap Finn — a fact, a wink, or a bounce");

        stageTag.setFont(FinverseTheme.pressStart(9));
        stageTag.setForeground(FinverseTheme.BRAND_POP);
        stageTag.setHorizontalAlignment(SwingConstants.CENTER);

        // Chrome header slot is short — fit Finn inside the allotted box (no 144px portrait clipping)
        if (chromeOnly) {
            portrait.setPreferredSize(new Dimension(portraitPx, portraitPx));
            portrait.setMinimumSize(new Dimension(72, 72));
            portrait.setMaximumSize(new Dimension(portraitPx + 8, portraitPx + 8));
        } else {
            int artH = Math.max(120, (PixelFinn.GRID_H + 4) * Math.max(3, portraitPx / 32));
            portrait.setPreferredSize(new Dimension(portraitPx + 16, artH));
            portrait.setMinimumSize(new Dimension(100, 120));
        }
        portrait.setOpaque(false);

        bubble.setFont(FinverseTheme.vt(15));
        bubble.setForeground(FinverseTheme.TEXT_PRIMARY);
        bubble.setHorizontalAlignment(SwingConstants.CENTER);
        bubble.setOpaque(true);
        bubble.setBackground(FinverseTheme.BG_PANEL);
        bubble.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 2),
                new EmptyBorder(6, 8, 6, 8)));
        // Keep bubble from stealing Finn's vertical space
        bubble.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        if (!chromeOnly) {
            add(stageTag, BorderLayout.NORTH);
        }
        add(portrait, BorderLayout.CENTER);
        if (!chromeOnly) {
            add(bubble, BorderLayout.SOUTH);
        }

        MouseAdapter click = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                playClickReaction();
            }
        };
        addMouseListener(click);
        portrait.addMouseListener(click);

        Timer idle = new Timer(50, e -> idleTick());
        idle.start();

        // Continuous mood: every ~45s (or forced refresh on state change via refreshFromPortfolio)
        Timer moodTimer = new Timer(45_000, e -> {
            if (forcedLine == null) {
                refreshFromPortfolio();
            }
        });
        moodTimer.start();
        refreshFromPortfolio();
    }

    private void idleTick() {
        phase++;
        if (blinkTicks > 0) {
            blinkTicks--;
            blink = blinkTicks > 0;
        } else {
            blinkCooldown--;
            if (blinkCooldown <= 0) {
                blinkTicks = 6;
                blinkCooldown = 60 + ThreadLocalRandom.current().nextInt(80);
            }
            blink = false;
        }

        if (fidgetTicks > 0) {
            fidgetTicks--;
            if (fidgetTicks == 0) {
                fidget = null;
            }
        } else {
            long idleMs = System.currentTimeMillis() - lastUserActivityMs;
            fidgetCooldown--;
            // Fidget every 20–40s of inactivity
            if (idleMs >= 20_000 && fidgetCooldown <= 0) {
                String[] pool = {"lookLeft", "lookRight", "stretch", "yawn"};
                fidget = pool[ThreadLocalRandom.current().nextInt(pool.length)];
                fidgetTicks = "yawn".equals(fidget) ? 40 : 28;
                fidgetCooldown = 400 + ThreadLocalRandom.current().nextInt(400); // 20–40s
            }
        }

        if (squash > 1.0) {
            squash = Math.max(1.0, squash - 0.06);
        } else if (squash < 1.0) {
            squash = Math.min(1.0, squash + 0.05);
        }
        portrait.repaint();
        repaint();
    }

    private void playClickReaction() {
        lastUserActivityMs = System.currentTimeMillis();
        int roll = ThreadLocalRandom.current().nextInt(3);
        switch (roll) {
            case 0 -> { // finance fact
                say(FinnCompanionService.randomClickFact());
            }
            case 1 -> { // wink
                fidget = "wink";
                fidgetTicks = 24;
                setMoodOverride(Mood.HAPPY);
                Timer t = new Timer(800, e -> clearMoodOverride());
                t.setRepeats(false);
                t.start();
            }
            default -> { // happy bounce
                squash = 1.4;
                setMoodOverride(Mood.PROUD);
                Timer t = new Timer(900, e -> clearMoodOverride());
                t.setRepeats(false);
                t.start();
            }
        }
    }

    public void celebrate() {
        squash = 1.35;
        setMoodOverride(Mood.PROUD);
        Timer t = new Timer(900, e -> clearMoodOverride());
        t.setRepeats(false);
        t.start();
    }

    public void reactLoss() {
        squash = 0.78;
        setMoodOverride(Mood.WORRIED);
        Timer t = new Timer(1200, e -> clearMoodOverride());
        t.setRepeats(false);
        t.start();
    }

    public void say(String line) {
        if (chromeOnly) {
            setToolTipText(line);
            return;
        }
        forcedLine = line;
        String shortLine = line.length() > 70 ? line.substring(0, 67) + "…" : line;
        bubble.setText("<html><center style='width:160px'>" + shortLine + "</center></html>");
        Timer clear = new Timer(12_000, e -> {
            forcedLine = null;
            refreshFromPortfolio();
        });
        clear.setRepeats(false);
        clear.start();
    }

    public void setMoodOverride(Mood mood) {
        this.forcedMood = mood;
        refreshFromPortfolio();
    }

    public void clearMoodOverride() {
        this.forcedMood = null;
        refreshFromPortfolio();
    }

    public void refreshFromPortfolio() {
        if (!(Session.getCurrentUser() instanceof Trader trader)) {
            currentStage = Stage.COPPER;
            currentMood = Mood.CALM;
            if (!chromeOnly) {
                stageTag.setText("FINN");
                if (forcedLine == null) {
                    bubble.setText("<html><center>Log in — I'll wait in the vault.</center></html>");
                }
            }
            portrait.repaint();
            return;
        }
        currentStage = FinnCompanionService.stageForLevel(trader.getLevel());
        currentMood = forcedMood != null ? forcedMood
                : FinnCompanionService.moodFor(trader, risk, trading, MarketHoursService.getInstance());
        if (!chromeOnly) {
            stageTag.setText(FinnCompanionService.stageLabel(currentStage).toUpperCase());
            if (forcedLine == null) {
                bubble.setText("<html><center>" + FinnCompanionService.moodCaption(currentMood) + "</center></html>");
            }
        } else {
            setToolTipText(FinnCompanionService.stageLabel(currentStage) + " — "
                    + FinnCompanionService.moodCaption(currentMood));
        }
        portrait.repaint();
    }

    private int pixelScale() {
        return Math.max(3, portraitPx / 32);
    }

    /** Fit the full 40×44 bible coin inside the portrait panel (no clipping). */
    private int fittedScale(int panelW, int panelH) {
        int byW = Math.max(2, (panelW - 8) / (PixelFinn.GRID_W + 2));
        int byH = Math.max(2, (panelH - 8) / (PixelFinn.GRID_H + 2));
        return Math.max(2, Math.min(byW, byH));
    }

    private final class PortraitCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2 + (int) ((squash - 1.0) * -4);
            if (squash < 1.0) {
                cy += (int) ((1.0 - squash) * 3);
            }
            int scale = fittedScale(getWidth(), getHeight());
            boolean doBlink = blink || "wink".equals(fidget) || "yawn".equals(fidget);
            String fid = "wink".equals(fidget) ? null : fidget;
            PixelFinn.paint(g2, cx, cy, scale, currentStage, currentMood, phase, doBlink, fid);
            g2.dispose();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (chromeOnly) {
            // soft spotlight behind header Finn so he reads as a character, not a clipped sticker
            Graphics2D g2 = (Graphics2D) g.create();
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            for (int i = 4; i >= 0; i--) {
                int a = 12 + i * 10;
                g2.setColor(new Color(255, 255, 255, a));
                int r = 28 + i * 10;
                g2.fillOval(cx - r, cy - r + 4, r * 2, r * 2);
            }
            g2.setColor(new Color(
                    FinverseTheme.ACCENT_GOLD.getRed(),
                    FinverseTheme.ACCENT_GOLD.getGreen(),
                    FinverseTheme.ACCENT_GOLD.getBlue(), 70));
            g2.fillOval(cx - 28, getHeight() - 16, 56, 12);
            g2.dispose();
            return;
        }
        // Soft podium under the portrait only — keep it low so it never covers Finn
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        int podiumH = 14;
        int y = getHeight() - podiumH - (bubble.isShowing() ? bubble.getHeight() + 8 : 8);
        if (y < getHeight() / 2) {
            y = getHeight() - podiumH - 4;
        }
        int w = Math.min(getWidth() - 16, 160);
        int x = (getWidth() - w) / 2;
        g2.setColor(new Color(FinverseTheme.CHROME_PRIMARY_LIGHT.getRed(),
                FinverseTheme.CHROME_PRIMARY_LIGHT.getGreen(),
                FinverseTheme.CHROME_PRIMARY_LIGHT.getBlue(), 180));
        g2.fillRoundRect(x, y, w, podiumH, 10, 10);
        g2.setColor(new Color(FinverseTheme.ACCENT_GOLD.getRed(),
                FinverseTheme.ACCENT_GOLD.getGreen(),
                FinverseTheme.ACCENT_GOLD.getBlue(), 160));
        g2.fillOval(getWidth() / 2 - 24, y + 8, 48, 10);
        g2.dispose();
    }
}
