package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.FinnCompanionService;
import com.mycompany.finverse.service.FinnCompanionService.Mood;
import com.mycompany.finverse.service.FinnCompanionService.Stage;
import com.mycompany.finverse.service.MarketHoursService;
import com.mycompany.finverse.service.RiskAnalyticsService;
import com.mycompany.finverse.service.TradingService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/** Compact Finn (legacy panel) — prefers AnimatedFinnStage in main chrome. */
public class FinnCompanionPanel extends JPanel {
    private final JLabel portrait = new JLabel();
    private final JLabel caption = new JLabel(" ");
    private final JLabel stageLabel = new JLabel(" ");
    private final TradingService trading = new TradingService();
    private final RiskAnalyticsService risk = new RiskAnalyticsService();
    private int bob;
    private boolean up = true;

    public FinnCompanionPanel() {
        setOpaque(false);
        setLayout(new BorderLayout(4, 2));
        setBorder(new EmptyBorder(8, 8, 8, 8));
        portrait.setHorizontalAlignment(SwingConstants.CENTER);
        caption.setFont(FinverseTheme.vt(15));
        caption.setForeground(FinverseTheme.TEXT_PRIMARY);
        caption.setHorizontalAlignment(SwingConstants.CENTER);
        stageLabel.setFont(FinverseTheme.pressStart(8));
        stageLabel.setForeground(FinverseTheme.BRAND_POP);
        stageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        add(stageLabel, BorderLayout.NORTH);
        add(portrait, BorderLayout.CENTER);
        add(caption, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(160, 170));

        Timer bobTimer = new Timer(100, e -> {
            if (up) {
                bob++;
                if (bob >= 3) up = false;
            } else {
                bob--;
                if (bob <= 0) up = true;
            }
            portrait.setBorder(new EmptyBorder(bob, 0, 3 - bob, 0));
        });
        bobTimer.start();

        Timer t = new Timer(5000, e -> refresh());
        t.start();
        refresh();
    }

    public void refresh() {
        if (!(Session.getCurrentUser() instanceof Trader trader)) {
            portrait.setIcon(PixelFinn.toIcon(Mood.CALM, 72));
            caption.setText("Log in to meet Finn");
            return;
        }
        Stage stage = FinnCompanionService.stageForLevel(trader.getLevel());
        Mood mood = FinnCompanionService.moodFor(trader, risk, trading, MarketHoursService.getInstance());
        portrait.setIcon(PixelFinn.toIcon(stage, mood, 72));
        portrait.setToolTipText(FinnCompanionService.stageLabel(stage) + " — " + mood);
        stageLabel.setText(FinnCompanionService.stageLabel(stage).toUpperCase());
        caption.setText("<html><center>" + FinnCompanionService.moodCaption(mood) + "</center></html>");
    }
}
