package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.MarketMode;
import com.mycompany.finverse.model.Session;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.model.VaultTrail;
import com.mycompany.finverse.observer.PriceEngine;
import com.mycompany.finverse.observer.PriceObserver;
import com.mycompany.finverse.service.TradingService;
import com.mycompany.finverse.service.MarketHoursService;
import com.mycompany.finverse.dao.WatchlistDao;
import com.mycompany.finverse.dao.StockDao;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class TradePanel extends JPanel implements PriceObserver {
    private final TradingService trading = new TradingService();
    private Trader trader;
    private final Runnable onBalanceChanged;
    private final Runnable onLossVisual;
    private final JLabel modeLabel = new JLabel();
    private final AnimatedFinnStage cornerFinn = new AnimatedFinnStage(110, true);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Symbol", "Buy price", "You own"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final Map<String, Integer> qtyBySymbol = new HashMap<>();
    private final Map<String, java.math.BigDecimal> avgBySymbol = new HashMap<>();
    private final JButton buyBtn;
    private final JButton sellBtn;
    private final JButton watchBtn;

    public TradePanel(Trader trader, Runnable onBalanceChanged) {
        this(trader, onBalanceChanged, null);
    }

    public TradePanel(Trader trader, Runnable onBalanceChanged, Runnable onLossVisual) {
        this.trader = trader;
        this.onBalanceChanged = onBalanceChanged;
        this.onLossVisual = onLossVisual;
        setLayout(new BorderLayout(10, 10));
        setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(this);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.add(UiTheme.title("Trade Gym"));
        titleRow.add(new JargonChip("ask"));
        titleRow.add(new JargonChip("qty"));
        titleRow.add(new JargonChip("buy"));
        titleRow.add(new JargonChip("sell"));
        top.add(titleRow, BorderLayout.WEST);

        JPanel east = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        east.setOpaque(false);
        updateModeLabel();
        modeLabel.setFont(FinverseTheme.vt(16));
        cornerFinn.setPreferredSize(new java.awt.Dimension(130, 120));
        cornerFinn.setToolTipText("Finn watches the tape with you");
        east.add(modeLabel);
        east.add(cornerFinn);
        top.add(east, BorderLayout.EAST);

        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(FinverseTheme.vt(18));
        table.getTableHeader().setBackground(FinverseTheme.CHROME_ACCENT);
        table.getTableHeader().setForeground(FinverseTheme.TEXT_PRIMARY);
        table.setFont(FinverseTheme.vt(18));
        styleAskColumn();

        buyBtn = PixelButton.gainButton("Buy");
        sellBtn = PixelButton.lossButton("Sell");
        watchBtn = PixelButton.goldButton("Watch +");
        buyBtn.addActionListener(e -> trade(true));
        sellBtn.addActionListener(e -> trade(false));
        watchBtn.addActionListener(e -> addToWatchlist());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(buyBtn);
        actions.add(sellBtn);
        actions.add(watchBtn);
        updateWatchGate();

        add(top, BorderLayout.NORTH);
        add(new PanelChrome(new JScrollPane(table)), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);

        reload();
        PriceEngine.getInstance().addObserver(this);
    }

    /** Watchlist pedagogy unlocks at unit 10 — don't skip via Trade Gym. */
    private void updateWatchGate() {
        boolean unlocked = trader != null && trader.getLearnerUnit() >= 10;
        watchBtn.setEnabled(unlocked);
        watchBtn.setToolTipText(unlocked
                ? "Add this symbol to your Watchlist"
                : "Watchlist unlocks after Vault unit 10 — scout mode comes later!");
        if (!unlocked) {
            watchBtn.setText("Watch + 🔒");
        } else {
            watchBtn.setText("Watch +");
        }
    }

    public JComponent coachBuyButton() {
        return buyBtn;
    }

    public void selectFirstRowForCoach() {
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private void styleAskColumn() {
        DefaultTableCellRenderer mint = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, focus, row, col);
                if (!sel) {
                    c.setForeground(FinverseTheme.ACCENT_GAIN_DARK);
                }
                return c;
            }
        };
        mint.setHorizontalAlignment(SwingConstants.LEFT);
        table.getColumnModel().getColumn(1).setCellRenderer(mint);
    }

    public void setTrader(Trader t) { this.trader = t; reload(); }

    private void updateModeLabel() {
        MarketMode mode = PriceEngine.getInstance().getGlobalMode();
        boolean live = mode == MarketMode.LIVE;
        modeLabel.setText((live ? "● LIVE" : "● SIM") + " · "
                + MarketHoursService.getInstance().statusMessage().toUpperCase());
        modeLabel.setForeground(MarketHoursService.getInstance().isOpen()
                ? FinverseTheme.ACCENT_GAIN_DARK : FinverseTheme.ACCENT_LOSS_DARK);
    }

    private void refreshCornerFinn() {
        cornerFinn.refreshFromPortfolio();
    }

    public void reload() {
        updateModeLabel();
        updateWatchGate();
        refreshCornerFinn();
        String keepSymbol = null;
        int sel = table.getSelectedRow();
        if (sel >= 0 && sel < model.getRowCount()) {
            Object v = model.getValueAt(sel, 0);
            if (v != null) keepSymbol = v.toString();
        }
        // Refresh column titles to formal terms once unlocked
        model.setColumnIdentifiers(new String[]{
                "Symbol",
                VaultTrail.displayFor(trader, "ask"),
                VaultTrail.displayFor(trader, "qty")
        });
        qtyBySymbol.clear();
        avgBySymbol.clear();
        try {
            for (Holding h : trading.holdings(trader.getId())) {
                qtyBySymbol.put(h.getSymbol(), h.getQuantity());
                avgBySymbol.put(h.getSymbol(), h.getAvgCost());
            }
            List<Stock> stocks = trading.allStocks();
            model.setRowCount(0);
            int restoreRow = -1;
            for (int i = 0; i < stocks.size(); i++) {
                Stock s = stocks.get(i);
                model.addRow(new Object[]{
                        s.getSymbol(),
                        "$" + s.buyPrice().setScale(2),
                        qtyBySymbol.getOrDefault(s.getSymbol(), 0)
                });
                if (keepSymbol != null && keepSymbol.equalsIgnoreCase(s.getSymbol())) {
                    restoreRow = i;
                }
            }
            if (restoreRow >= 0) {
                table.setRowSelectionInterval(restoreRow, restoreRow);
                table.scrollRectToVisible(table.getCellRect(restoreRow, 0, true));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    /** Live tape: update ask prices without wiping the user's row selection. */
    private void refreshPricesOnly() {
        updateModeLabel();
        try {
            Map<String, Stock> bySym = new HashMap<>();
            for (Stock s : trading.allStocks()) {
                bySym.put(s.getSymbol().toUpperCase(), s);
            }
            for (int r = 0; r < model.getRowCount(); r++) {
                Object symObj = model.getValueAt(r, 0);
                if (symObj == null) continue;
                Stock s = bySym.get(symObj.toString().toUpperCase());
                if (s != null) {
                    model.setValueAt("$" + s.buyPrice().setScale(2), r, 1);
                    model.setValueAt(qtyBySymbol.getOrDefault(s.getSymbol(), 0), r, 2);
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onPriceUpdate(Stock stock) {
        SwingUtilities.invokeLater(this::refreshPricesOnly);
    }

    private void trade(boolean buy) {
        int row = table.getSelectedRow();
        if (row < 0) {
            // Fallback: if only one stock, use it; else guide clearly
            if (model.getRowCount() == 1) {
                table.setRowSelectionInterval(0, 0);
                row = 0;
            } else {
                JOptionPane.showMessageDialog(this,
                        "Click a row in the list first (the company/symbol), then tap Buy or Sell.");
                return;
            }
        }
        String symbol = String.valueOf(model.getValueAt(row, 0));
        String qtyStr = JOptionPane.showInputDialog(this,
                (buy ? "Buy" : "Sell") + " how many shares of " + symbol + "?",
                "1");
        if (qtyStr == null || qtyStr.isBlank()) return;
        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be at least 1.");
                return;
            }
            if (buy) {
                trading.buyStock(trader, symbol, qty);
                com.mycompany.finverse.audio.SoundManager.get()
                        .play(com.mycompany.finverse.audio.SoundManager.TRADE_BUY);
            } else {
                java.math.BigDecimal avg = avgBySymbol.get(symbol);
                java.math.BigDecimal sellPx = null;
                try {
                    sellPx = trading.allStocks().stream()
                            .filter(s -> s.getSymbol().equalsIgnoreCase(symbol))
                            .findFirst().map(Stock::sellPrice).orElse(null);
                } catch (Exception ignored) {
                }
                trading.sellStock(trader, symbol, qty);
                com.mycompany.finverse.audio.SoundManager.get()
                        .play(com.mycompany.finverse.audio.SoundManager.TRADE_SELL);
                if (avg != null && sellPx != null && sellPx.compareTo(avg) < 0 && onLossVisual != null) {
                    onLossVisual.run();
                }
            }
            if (Session.getCurrentUser() instanceof Trader t) {
                this.trader = t;
            }
            if (onBalanceChanged != null) onBalanceChanged.run();
            // Keep the same symbol selected after the trade
            String traded = symbol;
            reload();
            for (int i = 0; i < model.getRowCount(); i++) {
                if (traded.equalsIgnoreCase(String.valueOf(model.getValueAt(i, 0)))) {
                    table.setRowSelectionInterval(i, i);
                    break;
                }
            }
            cornerFinn.celebrate();
            cornerFinn.say(buy
                    ? "Bought " + qty + " " + traded + " — slices in!"
                    : "Sold " + qty + " " + traded + " — cash back.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void addToWatchlist() {
        if (trader == null || trader.getLearnerUnit() < 10) {
            JOptionPane.showMessageDialog(this,
                    "Watchlist unlocks after Vault unit 10.\n"
                            + "Finish more trail units — then you can scout without buying.");
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Click a row in the list first, then tap Watch +.");
            return;
        }
        String symbol = String.valueOf(model.getValueAt(row, 0));
        try {
            new StockDao().findBySymbol(symbol).ifPresent(s -> {
                try {
                    new WatchlistDao().add(trader.getId(), s.getId());
                    JOptionPane.showMessageDialog(this, symbol + " added to watchlist.");
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, e.getMessage());
                }
            });
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
