package com.mycompany.finverse.ui;

import com.mycompany.finverse.model.Holding;
import com.mycompany.finverse.model.OptionContract;
import com.mycompany.finverse.model.OptionType;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.OptionsService;
import com.mycompany.finverse.service.TradingService;
import com.mycompany.finverse.util.ConfigLoader;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class OptionsPanel extends JPanel {
    private final OptionsService optionsService = new OptionsService();
    private final TradingService trading = new TradingService();
    private Trader trader;
    private final Runnable onBalanceChanged;
    private final JComboBox<String> stockBox = new JComboBox<>();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"CALL", "PUT"});
    private final JTextField strikeField = new JTextField("100");
    private final JTextField contractsField = new JTextField("1");
    private final JSpinner daysSpinner = new JSpinner(new SpinnerNumberModel(7, 1, 365, 1));
    private final JButton buyBtn;
    private final JLabel premiumLabel = new JLabel("Est. premium: —");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Symbol", "Type", "Strike", "Contracts", "Expiry", "Settled", "Payout"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public OptionsPanel(Trader trader, Runnable onBalanceChanged) {
        this.trader = trader;
        this.onBalanceChanged = onBalanceChanged;
        setLayout(new BorderLayout(10, 10));
        setBackground(FinverseTheme.BG_CANVAS);
        UiTheme.pad(this);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setOpaque(false);
        form.add(new JLabel("Stock (you hold)")); form.add(stockBox);
        form.add(new JLabel("Type")); form.add(typeBox);
        form.add(new JLabel("Strike")); form.add(strikeField);
        form.add(new JLabel("Contracts")); form.add(contractsField);
        form.add(new JLabel("Days to expiry")); form.add(daysSpinner);
        form.add(premiumLabel);
        buyBtn = PixelButton.gainButton("Buy option");
        buyBtn.addActionListener(e -> buyOption());
        form.add(buyBtn);

        strikeField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePremium(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePremium(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePremium(); }
        });
        contractsField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updatePremium(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updatePremium(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updatePremium(); }
        });

        add(UiTheme.title("Paper Options (simplified)"), BorderLayout.NORTH);
        add(form, BorderLayout.WEST);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(UiTheme.muted(
                        "Max you can lose = the premium you pay. "
                                + "Payout = intrinsic × contracts × 100 (same units as premium). "
                                + "Not real advice — paper practice only."),
                BorderLayout.SOUTH);
        reload();
    }

    public void setTrader(Trader t) { this.trader = t; reload(); }

    public javax.swing.JComponent coachBuyButton() {
        return buyBtn;
    }

    public void reload() {
        stockBox.removeAllItems();
        try {
            List<Holding> holdings = trading.holdings(trader.getId());
            for (Holding h : holdings) stockBox.addItem(h.getSymbol());
            model.setRowCount(0);
            for (OptionContract o : optionsService.listForUser(trader.getId())) {
                model.addRow(new Object[]{
                        o.getSymbol(), o.getOptionType(), o.getStrikePrice(),
                        o.getContracts(), o.getExpiryDate(),
                        o.isSettled() ? "Yes" : "Open",
                        o.getPayout() == null ? "—" : "$" + o.getPayout()
                });
            }
            updatePremium();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void updatePremium() {
        try {
            BigDecimal strike = new BigDecimal(strikeField.getText().trim());
            int contracts = Integer.parseInt(contractsField.getText().trim());
            premiumLabel.setText("Est. premium: $" + optionsService.estimatePremium(strike, contracts));
        } catch (Exception e) {
            premiumLabel.setText("Est. premium: —");
        }
    }

    private void buyOption() {
        if (stockBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Hold a stock first (Trade panel), then buy options on it.");
            return;
        }
        try {
            String symbol = stockBox.getSelectedItem().toString();
            OptionType type = OptionType.valueOf(typeBox.getSelectedItem().toString());
            BigDecimal strike = new BigDecimal(strikeField.getText().trim());
            int contracts = Integer.parseInt(contractsField.getText().trim());
            LocalDate expiry = LocalDate.now().plusDays(((Number) daysSpinner.getValue()).intValue());
            optionsService.buyOption(trader, symbol, type, strike, contracts, expiry);
            trader = trading.refreshTrader(trader.getId());
            reload();
            onBalanceChanged.run();
            JOptionPane.showMessageDialog(this, "Option purchased.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
