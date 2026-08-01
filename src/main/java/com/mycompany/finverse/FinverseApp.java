package com.mycompany.finverse;

import com.mycompany.finverse.observer.PriceEngine;
import com.mycompany.finverse.service.OptionsService;
import com.mycompany.finverse.service.*;
import com.mycompany.finverse.dao.StockDao;
import java.math.BigDecimal;
import com.mycompany.finverse.ui.AdminPanel;
import com.mycompany.finverse.ui.AuthFrame;
import com.mycompany.finverse.ui.MainFrame;
import com.mycompany.finverse.ui.UiTheme;
import com.mycompany.finverse.util.DbConnectionManager;
import javax.swing.SwingUtilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Finverse V2 — Paper Trading Lab entry point.
 */
public final class FinverseApp {
    private static final Logger log = LoggerFactory.getLogger(FinverseApp.class);

    private FinverseApp() {}

    public static void main(String[] args) {
        UiTheme.install();
        // Preload soft UI sounds (mute/volume from Preferences)
        com.mycompany.finverse.audio.SoundManager.get();
        DbConnectionManager.initialize();
        AdminPanel.seedDefaults();
        seedGamification();
        MarketHoursService.getInstance().start();
        CorporateActionService corporateActions = new CorporateActionService();
        NewsEventService newsEvents = new NewsEventService();
        SeasonService seasons = new SeasonService();
        corporateActions.start(); newsEvents.start(); seasons.start();

        PriceEngine.getInstance().start();
        OptionsService optionsService = new OptionsService();
        optionsService.startSettler();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            PriceEngine.getInstance().stop();
            optionsService.stopSettler();
            corporateActions.stop(); newsEvents.stop(); seasons.stop();
            DbConnectionManager.close();
            log.info("Finverse shut down");
        }));

        SwingUtilities.invokeLater(() -> {
            AuthFrame auth = new AuthFrame(() -> {
                MainFrame main = new MainFrame(optionsService);
                main.setVisible(true);
            });
            auth.setVisible(true);
            log.info("Finverse UI started");
        });
    }

    private static void seedGamification() {
        new BadgeCheckService().seed();
        new QuestService().seed();
        try {
            StockDao stocks = new StockDao();
            seedYield(stocks, "AAPL", "0.005"); seedYield(stocks, "MSFT", "0.008"); seedYield(stocks, "GOOG", "0.0");
            if (stocks.findBySymbol("FINN").isEmpty()) {
                new TradingService().addStock("FINN", "Finn Practice Co", new BigDecimal("10.00"));
            }
        } catch (Exception e) { log.warn("Market realism seed failed: {}", e.getMessage()); }
    }

    private static void seedYield(StockDao stocks, String symbol, String yield) throws Exception {
        var stock = stocks.findBySymbol(symbol);
        if (stock.isPresent()) stocks.updateDividendYield(stock.get().getId(), new BigDecimal(yield));
    }
}
