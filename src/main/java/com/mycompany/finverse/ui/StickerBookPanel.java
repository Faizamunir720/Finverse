package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.GamificationDao;
import com.mycompany.finverse.model.Badge;
import com.mycompany.finverse.model.Trader;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Sticker Book — badges as collectible stickers, not a table.
 */
public class StickerBookPanel extends JPanel {
    private Trader trader;
    private final GamificationDao dao = new GamificationDao();
    private final JPanel album = new JPanel(new GridLayout(0, 3, 12, 12));

    private static final Map<String, String> STICKER_ICON = Map.of(
            "FIRST_TRADE", "sticker_first_trade.png",
            "DIVERSIFIED", "sticker_diversified.png",
            "RISK_MANAGER", "sticker_risk_manager.png",
            "STEADY_HANDS", "sticker_steady_hands.png",
            "LONG_GAME", "sticker_long_game.png",
            "OPTIONS_ROOKIE", "sticker_options_rookie.png",
            "DIVIDEND_COLLECTOR", "sticker_dividend.png"
    );

    public StickerBookPanel(Trader trader) {
        this.trader = trader;
        setLayout(new BorderLayout(10, 10));
        setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(this);

        JLabel title = new JLabel("Sticker Book");
        title.setFont(FinverseTheme.pressStart(14));
        title.setForeground(FinverseTheme.BRAND_POP);

        JLabel hint = new JLabel("Collect stickers by playing with discipline — Finn keeps the album!");
        hint.setFont(FinverseTheme.vt(16));
        hint.setForeground(FinverseTheme.TEXT_SECONDARY);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        north.add(hint, BorderLayout.SOUTH);

        album.setOpaque(false);
        album.setBorder(new EmptyBorder(8, 8, 8, 8));

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(album), BorderLayout.CENTER);
        reload();
    }

    public void setTrader(Trader t) {
        this.trader = t;
        reload();
    }

    public void reload() {
        album.removeAll();
        try {
            Set<String> earned = new HashSet<>(dao.userBadgeCodes(trader.getId()));
            List<Badge> all = dao.allBadges();
            if (all.isEmpty()) {
                // fallback display of known codes
                for (String code : STICKER_ICON.keySet()) {
                    album.add(stickerCard(code, code.replace('_', ' '), "", earned.contains(code)));
                }
            } else {
                for (Badge b : all) {
                    album.add(stickerCard(b.getCode(), b.getName(), b.getDescription(),
                            earned.contains(b.getCode())));
                }
            }
        } catch (Exception e) {
            album.add(new JLabel("Could not load stickers: " + e.getMessage()));
        }
        album.revalidate();
        album.repaint();
    }

    private JPanel stickerCard(String code, String name, String desc, boolean unlocked) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setPreferredSize(new Dimension(160, 150));
        card.setBackground(unlocked ? FinverseTheme.BG_PANEL : FinverseTheme.CHROME_ACCENT);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 2),
                new EmptyBorder(8, 8, 8, 8)));

        String icon = STICKER_ICON.getOrDefault(code, "badge.png");
        JLabel art = new JLabel(FinverseTheme.loadIcon(icon, unlocked ? 48 : 32), SwingConstants.CENTER);
        if (!unlocked) {
            art.setEnabled(false);
            art.setText("?");
            art.setFont(FinverseTheme.pressStart(16));
            art.setHorizontalTextPosition(SwingConstants.CENTER);
            art.setVerticalTextPosition(SwingConstants.CENTER);
        }

        JLabel title = new JLabel("<html><center><b>" + (unlocked ? name : "Locked")
                + "</b><br/>" + (unlocked ? desc : "Keep playing to unlock") + "</center></html>",
                SwingConstants.CENTER);
        title.setFont(FinverseTheme.vt(14));
        title.setForeground(FinverseTheme.TEXT_PRIMARY);

        card.add(art, BorderLayout.CENTER);
        card.add(title, BorderLayout.SOUTH);
        return card;
    }
}
