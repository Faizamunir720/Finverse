package com.mycompany.finverse.ui;

import com.mycompany.finverse.dao.OrderDao;
import com.mycompany.finverse.model.Order;
import com.mycompany.finverse.model.OrderStatus;
import com.mycompany.finverse.model.OrderType;
import com.mycompany.finverse.model.Trader;
import com.mycompany.finverse.service.MarketHoursService;
import com.mycompany.finverse.service.OrderEngineService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class OrdersPanel extends JPanel {
    private Trader trader;
    private final OrderEngineService engine = new OrderEngineService();
    private final OrderDao dao = new OrderDao();
    private final JLabel status = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Symbol", "Type", "Target", "Qty", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private JComponent stopLossBtn;

    public OrdersPanel(Trader trader) {
        this.trader = trader;
        setLayout(new BorderLayout(8, 8));
        setOpaque(false);
        UiTheme.pad(this);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiTheme.title("Orders"), BorderLayout.WEST);
        top.add(status, BorderLayout.EAST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        for (OrderType type : new OrderType[]{OrderType.LIMIT_BUY, OrderType.LIMIT_SELL, OrderType.STOP_LOSS}) {
            PixelButton b = type == OrderType.LIMIT_BUY
                    ? PixelButton.gainButton(type.name())
                    : PixelButton.lossButton(type.name());
            b.addActionListener(e -> place(type));
            actions.add(b);
            if (type == OrderType.STOP_LOSS) {
                stopLossBtn = b;
            }
        }
        PixelButton cancel = PixelButton.goldButton("Cancel selected");
        cancel.addActionListener(e -> cancel());
        actions.add(cancel);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        reload();
    }

    public JComponent coachStopLossButton() {
        return stopLossBtn;
    }

    public void setTrader(Trader t) {
        trader = t;
        reload();
    }

    public void reload() {
        status.setText(MarketHoursService.getInstance().statusMessage().toUpperCase());
        status.setForeground(MarketHoursService.getInstance().isOpen()
                ? FinverseTheme.ACCENT_GAIN_DARK : FinverseTheme.ACCENT_LOSS_DARK);
        model.setRowCount(0);
        try {
            for (Order o : dao.byUser(trader.getId())) {
                model.addRow(new Object[]{o.getId(), o.getSymbol(), o.getOrderType(),
                        o.getTargetPrice(), o.getQuantity(), o.getStatus()});
            }
        } catch (Exception e) {
            status.setText(e.getMessage());
        }
    }

    private void place(OrderType type) {
        JTextField symbol = new JTextField();
        JTextField target = new JTextField();
        JTextField qty = new JTextField("1");
        Object[] fields = {"Symbol", symbol, "Target price", target, "Quantity", qty};
        if (JOptionPane.showConfirmDialog(this, fields, type.name(),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            engine.place(trader, symbol.getText().trim(), type,
                    new BigDecimal(target.getText().trim()),
                    Integer.parseInt(qty.getText().trim()));
            reload();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Order", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancel() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        if (model.getValueAt(row, 5) == OrderStatus.PENDING) {
            try {
                engine.cancelOrder(((Number) model.getValueAt(row, 0)).longValue());
                reload();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }
}
