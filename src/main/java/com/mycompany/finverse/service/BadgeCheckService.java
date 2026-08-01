package com.mycompany.finverse.service;

import com.mycompany.finverse.dao.GamificationDao;
import com.mycompany.finverse.dao.TransactionDao;
import com.mycompany.finverse.model.Badge;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.ui.FinverseTheme;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class BadgeCheckService {
    private final GamificationDao game = new GamificationDao();
    private final TransactionDao tx = new TransactionDao();

    private static final java.util.Map<String, String> ICONS = java.util.Map.of(
            "FIRST_TRADE", "sticker_first_trade.png",
            "DIVERSIFIED", "sticker_diversified.png",
            "RISK_MANAGER", "sticker_risk_manager.png",
            "STEADY_HANDS", "sticker_steady_hands.png",
            "LONG_GAME", "sticker_long_game.png",
            "OPTIONS_ROOKIE", "sticker_options_rookie.png",
            "DIVIDEND_COLLECTOR", "sticker_dividend.png"
    );

    public void seed() {
        try {
            for (String[] b : new String[][]{
                    {"FIRST_TRADE", "First Trade", "Complete a trade"},
                    {"DIVERSIFIED", "Diversified", "Hold five stocks"},
                    {"RISK_MANAGER", "Risk Manager", "Use stop losses"},
                    {"STEADY_HANDS", "Steady Hands", "Still holding after price fell 10% below your cost"},
                    {"LONG_GAME", "Long Game", "Hold any position for at least 24 hours"},
                    {"OPTIONS_ROOKIE", "Options Rookie", "Trade an option"},
                    {"DIVIDEND_COLLECTOR", "Dividend Collector", "Collect dividends"}
            }) {
                game.badge(new Badge(b[0], b[1], b[2]));
            }
        } catch (Exception ignored) {
        }
    }

    public void afterTrade(Trader t, int holdings) {
        award(t, "FIRST_TRADE");
        if (holdings >= 5) {
            award(t, "DIVERSIFIED");
        }
        // LONG_GAME is awarded by PriceEngine after a real hold duration — not by level.
    }

    public void stopLoss(Trader t) {
        award(t, "RISK_MANAGER");
        FinnCompanionService.flashProud();
    }

    public void steadyHands(Trader t) {
        award(t, "STEADY_HANDS");
        FinnCompanionService.flashProud();
    }

    /** Held a position long enough (see PriceEngine). */
    public void longGame(Trader t) {
        award(t, "LONG_GAME");
        FinnCompanionService.flashProud();
    }

    public void option(Trader t) {
        award(t, "OPTIONS_ROOKIE");
    }

    public void dividend(Trader t) {
        award(t, "DIVIDEND_COLLECTOR");
    }

    private void award(Trader t, String code) {
        try {
            if (game.hasBadge(t.getId(), code)) {
                return;
            }
            if (game.awardBadge(t.getId(), code)) {
                FinnCompanionService.flashProud();
                com.mycompany.finverse.audio.SoundManager.get()
                        .play(com.mycompany.finverse.audio.SoundManager.BADGE_UNLOCK);
                String icon = ICONS.getOrDefault(code, "badge.png");
                SwingUtilities.invokeLater(() -> {
                    ImageIcon img = FinverseTheme.loadIcon(icon, 48);
                    JOptionPane.showMessageDialog(null,
                            "New sticker unlocked!\n" + code.replace('_', ' '),
                            "Sticker Book", JOptionPane.INFORMATION_MESSAGE, img);
                });
            }
        } catch (Exception ignored) {
        }
    }
}
