package com.mycompany.f1_oop_project;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Live stock market GUI with buy/sell and multithreaded price updates.
 */
public class StockMenu extends CommonCalls implements DisplayMenu {
    private JFrame frame;
    private JTextArea stockDisplayArea;
    private UserAccountInfo user;
    private List<Stock> stocks;
    private volatile boolean updating;

    @Override
    public void displayMenuWithGui(Object object) {
        if (object instanceof UserAccountInfo) {
            this.user = (UserAccountInfo) object;
            this.stocks = stockHandler.loadAllData();
            createAndShowGUI();
        } else {
            JOptionPane.showMessageDialog(null, "Invalid user account info.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createAndShowGUI() {
        frame = new JFrame("Stock Market — Finverse");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(640, 420);
        frame.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout());

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 140, 190));
        JLabel titleLabel = new JLabel("Stock Market Menu", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        panel.add(titlePanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel buttonPanel = new JPanel(new GridLayout(1, 4, 6, 6));
        JButton viewStockButton = new JButton("View Live Prices");
        JButton buyStockButton = new JButton("Buy Shares");
        JButton sellStockButton = new JButton("Sell Shares");
        JButton viewBalanceButton = new JButton("View Balance");
        buttonPanel.add(viewStockButton);
        buttonPanel.add(buyStockButton);
        buttonPanel.add(sellStockButton);
        buttonPanel.add(viewBalanceButton);
        centerPanel.add(buttonPanel, BorderLayout.NORTH);

        stockDisplayArea = new JTextArea();
        stockDisplayArea.setEditable(false);
        stockDisplayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        centerPanel.add(new JScrollPane(stockDisplayArea), BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(45, 140, 190));
        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> {
            updating = false;
            frame.dispose();
        });
        bottomPanel.add(exitButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        viewStockButton.addActionListener(e -> startStockThreads());
        buyStockButton.addActionListener(e -> buyStock());
        sellStockButton.addActionListener(e -> sellStock());
        viewBalanceButton.addActionListener(e ->
                JOptionPane.showMessageDialog(frame,
                        "Account Balance: $" + String.format("%.2f", user.getBalance()),
                        "Account Balance", JOptionPane.INFORMATION_MESSAGE));

        frame.add(panel);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                updating = false;
            }
        });
        frame.setVisible(true);
        refreshStockDisplay();
    }

    private void refreshStockDisplay() {
        if (stocks == null || stocks.isEmpty()) {
            stockDisplayArea.setText("No stocks available. Ask an admin to add stocks.");
            return;
        }
        StringBuilder stockData = new StringBuilder("Live Stock Prices:\n");
        for (Stock stock : stocks) {
            stockData.append(String.format("Stock: %-12s | Current Price: $%.2f%n",
                    stock.getStockName(), stock.getCurrentPrice()));
        }
        stockDisplayArea.setText(stockData.toString());
    }

    private void startStockThreads() {
        if (stocks == null || stocks.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No stocks available to display.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (updating) {
            return;
        }
        updating = true;
        new Thread(() -> {
            try {
                while (updating) {
                    Thread.sleep(2000);
                    for (Stock stock : stocks) {
                        double change = (Math.random() - 0.5) * 10;
                        stock.setCurrentPrice(Math.max(1, stock.getCurrentPrice() + change));
                    }
                    SwingUtilities.invokeLater(this::refreshStockDisplay);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Live-Prices").start();
    }

    private void buyStock() {
        String stockName = JOptionPane.showInputDialog(frame, "Enter the name of the stock:",
                "Buy Shares", JOptionPane.PLAIN_MESSAGE);
        if (stockName == null) {
            return;
        }
        for (Stock stock : stocks) {
            if (stock.getStockName().equalsIgnoreCase(stockName.trim())) {
                String quantityStr = JOptionPane.showInputDialog(frame,
                        "Enter the number of shares to buy:", "Buy Shares", JOptionPane.PLAIN_MESSAGE);
                try {
                    int quantity = Integer.parseInt(quantityStr);
                    String resultMessage = user.buyStock(stock, quantity);
                    JOptionPane.showMessageDialog(frame, resultMessage,
                            resultMessage.startsWith("Successfully") ? "Success" : "Error",
                            resultMessage.startsWith("Successfully")
                                    ? JOptionPane.INFORMATION_MESSAGE
                                    : JOptionPane.ERROR_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(frame, "Invalid quantity entered.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }
        }
        JOptionPane.showMessageDialog(frame, "Stock not found.", "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void sellStock() {
        String stockName = JOptionPane.showInputDialog(frame, "Enter the name of the stock:",
                "Sell Shares", JOptionPane.PLAIN_MESSAGE);
        if (stockName == null) {
            return;
        }
        for (Stock stock : stocks) {
            if (stock.getStockName().equalsIgnoreCase(stockName.trim())) {
                String quantityStr = JOptionPane.showInputDialog(frame,
                        "Enter the number of shares to sell:", "Sell Shares", JOptionPane.PLAIN_MESSAGE);
                try {
                    int quantity = Integer.parseInt(quantityStr);
                    String resultMessage = user.sellStock(stock, quantity);
                    JOptionPane.showMessageDialog(frame, resultMessage,
                            resultMessage.startsWith("Successfully") ? "Success" : "Error",
                            resultMessage.startsWith("Successfully")
                                    ? JOptionPane.INFORMATION_MESSAGE
                                    : JOptionPane.ERROR_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(frame, "Invalid quantity entered.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            }
        }
        JOptionPane.showMessageDialog(frame, "Stock not found.", "Error", JOptionPane.ERROR_MESSAGE);
    }
}
