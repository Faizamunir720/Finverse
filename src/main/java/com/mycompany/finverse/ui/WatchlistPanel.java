package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.StockDao;
import com.mycompany.finverse.dao.WatchlistDao;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class WatchlistPanel extends JPanel {
    private Trader trader;
    private final WatchlistDao watchlist = new WatchlistDao();
    private final StockDao stocks = new StockDao();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Symbol", "Name", "Bid", "Ask"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final PixelButton addBtn;

    public WatchlistPanel(Trader trader) {
        this.trader = trader;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);
        UiTheme.pad(this);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiTheme.title("Watchlist"), BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        addBtn = PixelButton.gainButton("Add symbol");
        PixelButton remove = PixelButton.lossButton("Remove");
        addBtn.addActionListener(e -> add());
        remove.addActionListener(e -> remove());
        actions.add(addBtn);
        actions.add(remove);
        top.add(actions, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        reload();
    }

    public JComponent coachAddButton() {
        return addBtn;
    }

    public void setTrader(Trader t) {
        trader = t;
        reload();
    }

    public void reload() {
        model.setRowCount(0);
        try {
            for (long id : watchlist.stockIds(trader.getId())) {
                Stock s = stocks.findById(id).orElse(null);
                if (s != null) {
                    model.addRow(new Object[]{s.getId(), s.getSymbol(), s.getName(),
                            s.buyPrice(), s.sellPrice()});
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void add() {
        String symbol = JOptionPane.showInputDialog(this, "Symbol to watch:");
        if (symbol == null || symbol.isBlank()) return;
        try {
            Stock s = stocks.findBySymbol(symbol.trim())
                    .orElseThrow(() -> new IllegalArgumentException("Unknown symbol"));
            watchlist.add(trader.getId(), s.getId());
            reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void remove() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        try {
            watchlist.remove(trader.getId(), ((Number) model.getValueAt(row, 0)).longValue());
            reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
