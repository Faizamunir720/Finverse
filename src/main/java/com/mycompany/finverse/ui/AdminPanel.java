package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.UserDao;
import com.mycompany.finverse.model.MarketMode;
import com.mycompany.finverse.model.Person;
import com.mycompany.finverse.model.Stock;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.observer.PriceEngine;
import com.mycompany.finverse.service.AuthService;
import com.mycompany.finverse.service.TradingService;
import com.mycompany.finverse.util.ConfigLoader;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class AdminPanel extends JPanel {
    private final TradingService trading = new TradingService();
    private final UserDao userDao = new UserDao();
    private final DefaultTableModel tradersModel = new DefaultTableModel(
            new String[]{"Account", "Name", "Email", "Balance"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel stocksModel = new DefaultTableModel(
            new String[]{"Symbol", "Name", "Price", "Mode"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JLabel totals = new JLabel();
    private final JComboBox<String> modeBox = new JComboBox<>(new String[]{"SIMULATED", "LIVE"});

    public AdminPanel() {
        setLayout(new BorderLayout());
        setBackground(FinverseTheme.BG_CANVAS);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Traders", buildTraders());
        tabs.addTab("Stocks", buildStocks());
        tabs.addTab("System", buildSystem());
        add(tabs, BorderLayout.CENTER);
        reload();
    }

    private JPanel buildTraders() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(p);
        JTextField search = new JTextField();
        JButton go = UiTheme.secondaryButton("Search account #");
        go.addActionListener(e -> {
            try {
                var found = userDao.findByAccountNo(search.getText().trim());
                if (found.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Not found.");
                } else {
                    Person person = found.get();
                    String bal = person instanceof Trader t ? t.getBalance().toString() : "n/a";
                    JOptionPane.showMessageDialog(this,
                            person.getName() + "\n" + person.getEmail() + "\nBalance: $" + bal);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });
        JPanel north = new JPanel(new BorderLayout(8, 0));
        north.setOpaque(false);
        north.add(search, BorderLayout.CENTER);
        north.add(go, BorderLayout.EAST);
        p.add(north, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(tradersModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildStocks() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(p);
        JButton add = UiTheme.primaryButton("Add stock");
        add.addActionListener(e -> addStock());
        p.add(add, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(stocksModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildSystem() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(p);
        totals.setForeground(ConfigLoader.SEED_BROWN);
        modeBox.setSelectedItem(PriceEngine.getInstance().getGlobalMode().name());
        JButton applyMode = UiTheme.primaryButton("Apply market mode");
        applyMode.addActionListener(e -> {
            MarketMode mode = MarketMode.valueOf(modeBox.getSelectedItem().toString());
            PriceEngine.getInstance().setGlobalMode(mode);
            reload();
            JOptionPane.showMessageDialog(this, "Market mode set to " + mode);
        });
        JButton reset = UiTheme.dangerButton("Reset demo data");
        reset.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this,
                    "Delete ALL users, stocks, trades? This cannot be undone.",
                    "Confirm reset", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                try {
                    userDao.deleteAllDemoData();
                    seedDefaults();
                    reload();
                    JOptionPane.showMessageDialog(this, "Demo data reset. Seed stocks added.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });
        p.add(totals);
        p.add(Box.createVerticalStrut(12));
        p.add(new JLabel("Global price mode"));
        p.add(modeBox);
        p.add(Box.createVerticalStrut(8));
        p.add(applyMode);
        p.add(Box.createVerticalStrut(16));
        p.add(reset);
        return p;
    }

    public void reload() {
        tradersModel.setRowCount(0);
        stocksModel.setRowCount(0);
        try {
            for (Trader t : userDao.findAllTraders()) {
                tradersModel.addRow(new Object[]{
                        t.getAccountNo(), t.getName(), t.getEmail(),
                        "$" + t.getBalance().setScale(2)
                });
            }
            for (Stock s : trading.allStocks()) {
                stocksModel.addRow(new Object[]{
                        s.getSymbol(), s.getName(),
                        "$" + s.getCurrentPrice().setScale(2), s.getMode()
                });
            }
            totals.setText("Total trader cash: $" + userDao.totalTraderCash().setScale(2));
            modeBox.setSelectedItem(PriceEngine.getInstance().getGlobalMode().name());
        } catch (Exception e) {
            totals.setText("Error: " + e.getMessage());
        }
    }

    private void addStock() {
        JTextField symbol = new JTextField();
        JTextField name = new JTextField();
        JTextField price = new JTextField("100");
        Object[] fields = {"Symbol", symbol, "Name", name, "Start price", price};
        int ok = JOptionPane.showConfirmDialog(this, fields, "Add stock", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            trading.addStock(symbol.getText().trim(), name.getText().trim(),
                    new BigDecimal(price.getText().trim()));
            reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    public static void seedDefaults() {
        TradingService trading = new TradingService();
        try {
            if (trading.allStocks().isEmpty()) {
                trading.addStock("AAPL", "Apple Inc.", new BigDecimal("190"));
                trading.addStock("MSFT", "Microsoft", new BigDecimal("420"));
                trading.addStock("GOOG", "Alphabet", new BigDecimal("175"));
            }
        } catch (Exception ignored) {
        }
        // Invite-only admin — never offered on the public signup form
        try {
            new AuthService().ensureSeedAdmin(
                    "admin@finverse.local",
                    "Finverse Admin",
                    "finverse-admin");
        } catch (Exception ignored) {
        }
    }
}
