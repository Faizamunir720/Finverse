package com.mycompany.f1_oop_project;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * User GUI menu: banking + stock market access.
 */
public class UserMenu extends CommonCalls implements DisplayMenu {
    @Override
    public void displayMenuWithGui(Object object) {
        if (object instanceof UserAccountInfo) {
            displayUserMenuWithGUI((UserAccountInfo) object);
        } else {
            JOptionPane.showMessageDialog(null, "Invalid object type", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void displayUserMenuWithGUI(UserAccountInfo user) {
        JFrame userMenuFrame = new JFrame("User Menu — Finverse");
        userMenuFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        userMenuFrame.setSize(520, 560);
        userMenuFrame.setLayout(new BorderLayout());
        userMenuFrame.setLocationRelativeTo(null);

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(45, 140, 190));
        JLabel titleLabel = new JLabel("Welcome to Your Account Menu", SwingConstants.CENTER);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 20));
        titlePanel.add(titleLabel);
        userMenuFrame.add(titlePanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(9, 1, 8, 8));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        menuPanel.setBackground(Color.WHITE);

        JLabel welcomeLabel = new JLabel("Hello, " + user.getName(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 18));
        welcomeLabel.setForeground(new Color(45, 140, 190));

        JLabel balanceLabel = new JLabel("Your Balance: $" + String.format("%.2f", user.getBalance()),
                SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        balanceLabel.setForeground(new Color(45, 140, 190));

        JButton accountInfoButton = styled("View Account Info");
        JButton depositButton = styled("Deposit Money");
        JButton withdrawButton = styled("Withdraw Money");
        JButton transferButton = styled("Transfer Money");
        JButton portfolioButton = styled("View Portfolio");
        JButton stockMenuButton = styled("Stock Market Menu");
        JButton exitButton = styled("Exit");

        menuPanel.add(welcomeLabel);
        menuPanel.add(balanceLabel);
        menuPanel.add(accountInfoButton);
        menuPanel.add(depositButton);
        menuPanel.add(withdrawButton);
        menuPanel.add(transferButton);
        menuPanel.add(portfolioButton);
        menuPanel.add(stockMenuButton);
        menuPanel.add(exitButton);
        userMenuFrame.add(menuPanel, BorderLayout.CENTER);

        accountInfoButton.addActionListener(e -> {
            JTextArea area = new JTextArea(user.displayAccountInfo());
            area.setEditable(false);
            JOptionPane.showMessageDialog(userMenuFrame, new JScrollPane(area),
                    "Account Info", JOptionPane.INFORMATION_MESSAGE);
        });

        depositButton.addActionListener(e -> {
            String amountStr = showCustomInputDialog(userMenuFrame, "Enter amount to deposit:");
            if (amountStr != null && !amountStr.trim().isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    user.deposit(amount);
                    balanceLabel.setText("Your Balance: $" + String.format("%.2f", user.getBalance()));
                    JOptionPane.showMessageDialog(userMenuFrame, "Deposited: $" + amount);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(userMenuFrame, "Invalid amount entered.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        withdrawButton.addActionListener(e -> {
            String amountStr = showCustomInputDialog(userMenuFrame, "Enter amount to withdraw:");
            if (amountStr != null && !amountStr.trim().isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    if (user.withdraw(amount)) {
                        balanceLabel.setText("Your Balance: $" + String.format("%.2f", user.getBalance()));
                        JOptionPane.showMessageDialog(userMenuFrame, "Withdrawn: $" + amount);
                    } else {
                        JOptionPane.showMessageDialog(userMenuFrame, "Insufficient balance.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(userMenuFrame, "Invalid amount entered.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        transferButton.addActionListener(e -> {
            String recipientAccount = showCustomInputDialog(userMenuFrame,
                    "Enter recipient's account number:");
            if (recipientAccount != null && !recipientAccount.trim().isEmpty()) {
                UserAccountInfo recipient = findUserByAccount(recipientAccount.trim());
                if (recipient == null) {
                    JOptionPane.showMessageDialog(userMenuFrame, "Recipient not found.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (recipient.getAccountNumber().equalsIgnoreCase(user.getAccountNumber())) {
                    JOptionPane.showMessageDialog(userMenuFrame, "Cannot transfer to yourself.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String amountStr = showCustomInputDialog(userMenuFrame, "Enter amount to transfer:");
                if (amountStr != null && !amountStr.trim().isEmpty()) {
                    try {
                        double amount = Double.parseDouble(amountStr);
                        if (user.withdraw(amount)) {
                            recipient.deposit(amount);
                            balanceLabel.setText("Your Balance: $"
                                    + String.format("%.2f", user.getBalance()));
                            JOptionPane.showMessageDialog(userMenuFrame,
                                    "Transferred $" + amount + " to " + recipient.getName());
                        } else {
                            JOptionPane.showMessageDialog(userMenuFrame, "Insufficient balance.",
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(userMenuFrame, "Invalid amount entered.",
                                "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        portfolioButton.addActionListener(e -> {
            JTextArea area = new JTextArea(user.displayPortfolio());
            area.setEditable(false);
            JScrollPane scroll = new JScrollPane(area);
            scroll.setPreferredSize(new Dimension(400, 280));
            JOptionPane.showMessageDialog(userMenuFrame, scroll, "Portfolio",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        stockMenuButton.addActionListener(e -> new StockMenu().displayMenuWithGui(user));
        exitButton.addActionListener(e -> userMenuFrame.dispose());

        userMenuFrame.setVisible(true);
    }

    private static JButton styled(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(45, 140, 190));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(new RoundedBorder(12));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static UserAccountInfo findUserByAccount(String accountNumber) {
        List<UserAccountInfo> users = userHandler.loadAllData();
        for (UserAccountInfo user : users) {
            if (user.getAccountNumber().equalsIgnoreCase(accountNumber)) {
                return user;
            }
        }
        return null;
    }

    private static String showCustomInputDialog(JFrame parentFrame, String message) {
        final String[] result = new String[1];
        JDialog dialog = new JDialog(parentFrame, "Input", true);
        dialog.setLayout(new FlowLayout());
        dialog.setSize(320, 140);
        JTextField textField = new JTextField(18);
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Cancel");
        okButton.addActionListener(e -> {
            result[0] = textField.getText();
            dialog.setVisible(false);
        });
        cancelButton.addActionListener(e -> {
            result[0] = null;
            dialog.setVisible(false);
        });
        dialog.add(new JLabel(message));
        dialog.add(textField);
        dialog.add(okButton);
        dialog.add(cancelButton);
        dialog.setLocationRelativeTo(parentFrame);
        dialog.setVisible(true);
        return result[0];
    }
}
