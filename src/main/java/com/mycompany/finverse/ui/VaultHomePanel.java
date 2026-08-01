package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.VaultTrail;
import com.mycompany.finverse.service.GamificationService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Play home — wavy Vault Trail map with detailed guardians (not a linear chip row).
 * Cleared + next nodes open; ahead stays locked; highest unit still drives gym unlocks.
 */
public class VaultHomePanel extends JPanel {
    private Trader trader;
    private final Consumer<VaultTrail.Unit> onOpenUnit;
    private final VaultTrailMapPanel trail;
    private final JLabel streak = new JLabel();
    private final JScrollPane scroll;
    private final GamificationService gamification = new GamificationService();

    public VaultHomePanel(Trader trader, Consumer<VaultTrail.Unit> onOpenUnit) {
        this.trader = trader;
        this.onOpenUnit = onOpenUnit;
        this.trail = new VaultTrailMapPanel(trader, onOpenUnit);
        setLayout(new BorderLayout(0, 12));
        setBackground(FinverseTheme.BG_CANVAS);
        setBorder(new EmptyBorder(16, 16, 12, 12));

        JLabel title = new JLabel("Vault Trail");
        title.setFont(FinverseTheme.pressStart(16));
        title.setForeground(FinverseTheme.BRAND_POP);

        JLabel sub = new JLabel("Coin Meadow · tap a host to play · chapters named along the path");
        sub.setFont(FinverseTheme.vt(16));
        sub.setForeground(FinverseTheme.TEXT_SECONDARY);

        streak.setFont(FinverseTheme.vt(15));
        streak.setForeground(FinverseTheme.TEXT_SECONDARY);

        JButton play = PixelButton.primaryButton("Play next");
        play.setFont(FinverseTheme.vt(20));
        play.setPreferredSize(new Dimension(160, 40));
        play.addActionListener(e -> {
            if (onOpenUnit != null) onOpenUnit.accept(null);
        });

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        title.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        streak.setAlignmentX(LEFT_ALIGNMENT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(sub);
        heading.add(Box.createVerticalStrut(4));
        heading.add(streak);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.CENTER);
        JPanel playWrap = new JPanel();
        playWrap.setOpaque(false);
        playWrap.add(play);
        top.add(playWrap, BorderLayout.EAST);

        scroll = new JScrollPane(trail);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(FinverseTheme.BG_CANVAS);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        reload();
    }

    public void setTrader(Trader t) {
        this.trader = t;
        trail.setTrader(t);
        reload();
    }

    public void reload() {
        gamification.checkin(trader);
        VaultTrail.Unit next = VaultTrail.nextFor(trader);
        streak.setText("Streak " + trader.getCheckinStreak()
                + "   ·   " + trader.getDailyGoalMin() + " min goal"
                + "   ·   cleared " + trader.getLearnerUnit() + "/" + VaultTrail.UNITS.size()
                + (next == null ? "   ·   trail complete" : "   ·   next: unit " + next.id()));
        trail.setTrader(trader);
        trail.reload();
        SwingUtilities.invokeLater(() -> {
            scroll.getVerticalScrollBar().setValue(trail.currentNodeScrollY());
        });
    }
}
