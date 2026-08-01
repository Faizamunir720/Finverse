package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.NewsEventDao;
import com.mycompany.finverse.dao.StockDao;
import com.mycompany.finverse.model.NewsEvent;
import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.FinnCompanionService;
import com.mycompany.finverse.service.FinnCompanionService.Mood;
import com.mycompany.finverse.service.FinnCompanionService.Stage;
import com.mycompany.finverse.service.MarketHoursService;
import com.mycompany.finverse.service.RiskAnalyticsService;
import com.mycompany.finverse.service.TradingService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 * Market Wire — Finn-voiced ticker with Bud (bull) / Bea (bear) mood icon.
 */
public class MarketWirePanel extends JPanel {
    private final JLabel budBea = new JLabel();
    private final JLabel line = new JLabel("Finn says: waking up…");
    private final TradingService trading = new TradingService();
    private final RiskAnalyticsService risk = new RiskAnalyticsService();
    private final NewsEventDao newsDao = new NewsEventDao();
    private final StockDao stockDao = new StockDao();

    public MarketWirePanel() {
        setLayout(new BorderLayout(8, 0));
        setBackground(FinverseTheme.WIRE_BG);
        setBorder(new EmptyBorder(6, 12, 6, 12));
        setPreferredSize(new Dimension(10, 32));

        budBea.setPreferredSize(new Dimension(24, 24));
        line.setFont(FinverseTheme.vt(18));
        line.setForeground(FinverseTheme.WIRE_FG);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(budBea);
        left.add(line);
        add(left, BorderLayout.CENTER);

        Timer t = new Timer(4000, e -> refresh());
        t.start();
        refresh();
    }

    public void refresh() {
        SwingUtilities.invokeLater(() -> {
            boolean bull = FinnCompanionService.isBullishMood();
            budBea.setIcon(FinverseTheme.loadIcon(bull ? "bud.png" : "bea.png", 22));
            budBea.setToolTipText(bull ? "Bud the Bull — upbeat market mood" : "Bea the Bear — cautious market mood");

            boolean open = true;
            try {
                open = MarketHoursService.getInstance().isOpen();
            } catch (Exception ignored) {
            }

            String headline = null;
            String hot = null;
            try {
                List<NewsEvent> recent = newsDao.recent(1);
                if (!recent.isEmpty()) {
                    headline = recent.get(0).getHeadline();
                    hot = recent.get(0).getSymbol();
                }
                if (hot == null) {
                    List<Stock> stocks = stockDao.findAll();
                    if (!stocks.isEmpty()) {
                        hot = stocks.get((int) (System.currentTimeMillis() / 15000 % stocks.size())).getSymbol();
                    }
                }
            } catch (Exception ignored) {
            }

            Mood mood = Mood.CALM;
            if (Session.getCurrentUser() instanceof Trader trader) {
                mood = FinnCompanionService.moodFor(trader, risk, trading,
                        MarketHoursService.getInstance());
            }
            line.setText(FinnCompanionService.wireLine(
                    Session.getCurrentUser() instanceof Trader t ? t : null,
                    open, headline, mood, hot));
        });
    }
}
