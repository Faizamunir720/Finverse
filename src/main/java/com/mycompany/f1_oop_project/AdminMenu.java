package com.mycompany.f1_oop_project;

import javax.swing.*;
import java.awt.*;

/**
 * Admin GUI menu implementing DisplayMenu.
 */
public class AdminMenu extends CommonCalls implements DisplayMenu {
    @Override
    public void displayMenuWithGui(Object object) {
        if (!(object instanceof Admin)) {
            JOptionPane.showMessageDialog(null, "Invalid object type.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Admin admin = (Admin) object;

        JFrame adminFrame = new JFrame("Admin Menu — Finverse");
        adminFrame.setSize(520, 560);
        adminFrame.setLayout(new BorderLayout());
        adminFrame.getContentPane().setBackground(new Color(248, 248, 248));
        adminFrame.setLocationRelativeTo(null);

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 140, 190));
        JLabel welcomeLabel = new JLabel("Welcome, Admin " + admin.getName(), JLabel.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(Color.WHITE);
        titlePanel.add(welcomeLabel);
        adminFrame.add(titlePanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        buttonPanel.setBackground(new Color(248, 248, 248));

        JButton viewUsersButton = createStyledButton("View All Users", new Color(72, 133, 237));
        JButton searchUserButton = createStyledButton("Search User by Account #", new Color(0, 153, 153));
        JButton totalBalanceButton = createStyledButton("Display Total Balance", new Color(40, 180, 99));
        JButton accountSummaryButton = createStyledButton("Generate Account Summary", new Color(255, 193, 7));
        JButton addStocksButton = createStyledButton("Add Stocks", new Color(128, 0, 128));
        JButton exitButton = createStyledButton("Exit", new Color(217, 83, 79));

        buttonPanel.add(viewUsersButton);
        buttonPanel.add(searchUserButton);
        buttonPanel.add(totalBalanceButton);
        buttonPanel.add(accountSummaryButton);
        buttonPanel.add(addStocksButton);
        buttonPanel.add(exitButton);
        adminFrame.add(buttonPanel, BorderLayout.CENTER);

        viewUsersButton.addActionListener(e -> {
            String userData = admin.DisplayAllUsers();
            showTextDialog(adminFrame, "All Users", userData);
        });

        searchUserButton.addActionListener(e -> {
            String accountNumber = JOptionPane.showInputDialog(adminFrame,
                    "Enter account number:", "Search User", JOptionPane.PLAIN_MESSAGE);
            if (accountNumber == null || accountNumber.trim().isEmpty()) {
                return;
            }
            try {
                UserAccountInfo found = admin.searchUserByAccountNumber(accountNumber.trim());
                showTextDialog(adminFrame, "User Found", found.displayAccountInfo()
                        + "\n\n" + found.displayPortfolio());
            } catch (CustomException ex) {
                JOptionPane.showMessageDialog(adminFrame, ex.getMessage(), "Not Found",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        totalBalanceButton.addActionListener(e -> {
            double totalBalance = admin.displayTotalBalance();
            JOptionPane.showMessageDialog(adminFrame,
                    "Total Balance across all user accounts: $" + String.format("%.2f", totalBalance),
                    "Total Balance", JOptionPane.INFORMATION_MESSAGE);
        });

        accountSummaryButton.addActionListener(e ->
                showTextDialog(adminFrame, "Account Summary", admin.generateAccountSummary()));

        addStocksButton.addActionListener(e -> {
            AddStocksGUI addStocksGUI = new AddStocksGUI();
            addStocksGUI.showAddStocksGUI(adminFrame);
        });

        exitButton.addActionListener(e -> adminFrame.dispose());

        adminFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        adminFrame.setVisible(true);
    }

    private void showTextDialog(JFrame parent, String title, String text) {
        JTextArea textArea = new JTextArea(text);
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(420, 320));
        JOptionPane.showMessageDialog(parent, scrollPane, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setBorder(new RoundedBorder(14));
        button.setMargin(new Insets(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
