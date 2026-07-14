package com.mycompany.f1_oop_project;

import javax.swing.*;
import java.awt.*;

/**
 * GUI for admins to add new stocks to the market.
 */
public class AddStocksGUI {
    public void showAddStocksGUI(JFrame parentFrame) {
        JFrame addStocksFrame = new JFrame("Add Stocks — Finverse");
        addStocksFrame.setSize(420, 280);
        addStocksFrame.setLayout(new BorderLayout());
        addStocksFrame.setLocationRelativeTo(parentFrame);

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 140, 190));
        JLabel titleLabel = new JLabel("Add New Stock");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 18));
        titlePanel.add(titleLabel);

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        formPanel.add(new JLabel("Stock Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Initial Price:"));
        formPanel.add(priceField);

        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Stock");
        JButton cancelButton = new JButton("Cancel");
        addButton.setBackground(new Color(45, 140, 190));
        addButton.setForeground(Color.WHITE);
        addButton.setBorder(new RoundedBorder(10));
        cancelButton.setBorder(new RoundedBorder(10));
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);

        addStocksFrame.add(titlePanel, BorderLayout.NORTH);
        addStocksFrame.add(formPanel, BorderLayout.CENTER);
        addStocksFrame.add(buttonPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            if (name.isEmpty() || priceText.isEmpty()) {
                JOptionPane.showMessageDialog(addStocksFrame, "Please fill in all fields.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double price = Double.parseDouble(priceText);
                if (price <= 0) {
                    JOptionPane.showMessageDialog(addStocksFrame, "Price must be greater than 0.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                boolean exists = CommonCalls.stockHandler.loadAllData().stream()
                        .anyMatch(s -> s.getStockName().equalsIgnoreCase(name));
                if (exists) {
                    JOptionPane.showMessageDialog(addStocksFrame, "A stock with that name already exists.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Stock stock = new Stock(name, price);
                CommonCalls.stockHandler.saveData(stock);
                JOptionPane.showMessageDialog(addStocksFrame, "Stock added successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                addStocksFrame.dispose();
                if (parentFrame != null) {
                    parentFrame.setVisible(true);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(addStocksFrame, "Please enter a valid price.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> {
            addStocksFrame.dispose();
            if (parentFrame != null) {
                parentFrame.setVisible(true);
            }
        });

        if (parentFrame != null) {
            parentFrame.setVisible(false);
        }
        addStocksFrame.setVisible(true);
    }
}
