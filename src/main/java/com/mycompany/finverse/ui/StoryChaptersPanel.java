package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.GamificationDao;
import com.mycompany.finverse.dao.HoldingDao;
import com.mycompany.finverse.dao.OrderDao;
import com.mycompany.finverse.dao.TransactionDao;
import com.mycompany.finverse.model.Order;
import com.mycompany.finverse.model.OrderType;
import com.mycompany.finverse.model.StoryChapters;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.Transaction;
import com.mycompany.finverse.model.TransactionType;
import com.mycompany.finverse.service.FinnCompanionService;
import com.mycompany.finverse.service.GamificationService;
import com.mycompany.finverse.service.RiskAnalyticsService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

/**
 * Story campaign — narrative chapters wrapping quest/badge conditions.
 */
public class StoryChaptersPanel extends JPanel {
    private Trader trader;
    private final GamificationDao gdao = new GamificationDao();
    private final HoldingDao holdings = new HoldingDao();
    private final TransactionDao txs = new TransactionDao();
    private final OrderDao orders = new OrderDao();
    private final RiskAnalyticsService risk = new RiskAnalyticsService();
    private final GamificationService xp = new GamificationService();
    private final JPanel list = new JPanel();

    public StoryChaptersPanel(Trader trader) {
        this.trader = trader;
        setLayout(new BorderLayout(10, 10));
        setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(this);

        JLabel title = new JLabel("Story with Finn");
        title.setFont(FinverseTheme.pressStart(14));
        title.setForeground(FinverseTheme.BRAND_POP);

        JLabel sub = new JLabel("A campaign of chapters — Finn guides you. Same goals, better story.");
        sub.setFont(FinverseTheme.vt(16));
        sub.setForeground(FinverseTheme.TEXT_SECONDARY);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.NORTH);
        north.add(sub, BorderLayout.SOUTH);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);
        reload();
    }

    public void setTrader(Trader t) {
        this.trader = t;
        reload();
    }

    public void reload() {
        list.removeAll();
        evaluateAndMaybeComplete();
        for (StoryChapters.Chapter ch : StoryChapters.ALL) {
            boolean done = isComplete(ch);
            list.add(chapterCard(ch, done));
            list.add(Box.createVerticalStrut(10));
        }
        list.revalidate();
        list.repaint();
    }

    private boolean isComplete(StoryChapters.Chapter ch) {
        try {
            return switch (ch.questCondition()) {
                case "FIRST_DEPOSIT" -> hasTx(TransactionType.DEPOSIT);
                case "FIRST_TRADE" -> gdao.hasBadge(trader.getId(), "FIRST_TRADE") || hasTx(TransactionType.BUY);
                case "MAX_HOLDING_30" -> {
                    var list = holdings.findByUser(trader.getId());
                    double conc = risk.getConcentrationRisk(trader);
                    // Equity-only concentration ≤30% and at least 2 holdings (cash dumps don't count)
                    yield conc > 0 && conc <= 30 && list.size() >= 2;
                }
                case "STEADY_HANDS" -> gdao.hasBadge(trader.getId(), "STEADY_HANDS");
                case "FIRST_STOP_LOSS" -> trader.isFirstStopLossPlaced()
                        || hasOrderType(OrderType.STOP_LOSS);
                case "LIMIT_AND_STOP_WEEK" -> (hasOrderType(OrderType.LIMIT_BUY) || hasOrderType(OrderType.LIMIT_SELL))
                        && hasOrderType(OrderType.STOP_LOSS);
                default -> false;
            };
        } catch (Exception e) {
            return false;
        }
    }

    private void evaluateAndMaybeComplete() {
        for (StoryChapters.Chapter ch : StoryChapters.ALL) {
            if (!isComplete(ch)) {
                continue;
            }
            String reason = "Story: " + ch.code();
            try {
                if (!gdao.hasXpReason(trader.getId(), reason)) {
                    xp.awardXp(trader, 20 + ch.number() * 5, reason);
                    FinnCompanionService.flashProud();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private boolean hasTx(TransactionType type) throws Exception {
        List<Transaction> all = txs.findByUser(trader.getId());
        return all.stream().anyMatch(t -> t.getType() == type);
    }

    private boolean hasOrderType(OrderType type) throws Exception {
        for (Order o : orders.byUser(trader.getId())) {
            if (o.getOrderType() == type) {
                return true;
            }
        }
        return false;
    }

    private JPanel chapterCard(StoryChapters.Chapter ch, boolean done) {
        JPanel card = new JPanel(new BorderLayout(8, 4));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setBackground(done ? FinverseTheme.ACCENT_GAIN : FinverseTheme.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(FinverseTheme.TEXT_PRIMARY, 2),
                new EmptyBorder(10, 12, 10, 12)));

        JLabel head = new JLabel("Chapter " + ch.number() + " — " + ch.title()
                + (done ? "  ✓" : ""));
        head.setFont(FinverseTheme.pressStart(9));
        head.setForeground(FinverseTheme.TEXT_PRIMARY);

        JLabel body = new JLabel("<html>" + ch.blurb() + "</html>");
        body.setFont(FinverseTheme.vt(16));
        body.setForeground(FinverseTheme.TEXT_PRIMARY);

        JLabel finn = new JLabel(PixelFinn.toIcon(
                done ? com.mycompany.finverse.service.FinnCompanionService.Mood.PROUD
                        : com.mycompany.finverse.service.FinnCompanionService.Mood.CALM,
                48));

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(finn, BorderLayout.EAST);
        return card;
    }
}
